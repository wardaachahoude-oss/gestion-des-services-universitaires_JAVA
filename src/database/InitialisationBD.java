package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class InitialisationBD {
    private InitialisationBD() {}

    public static void initialiser() throws SQLException {
        try (Connection c = ConnexionBD.getConnection();
             Statement s = c.createStatement()) {

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS utilisateur (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nom VARCHAR(80) NOT NULL,
                    prenom VARCHAR(80) NOT NULL,
                    email VARCHAR(150) NOT NULL UNIQUE,
                    mot_de_passe VARCHAR(255) NOT NULL,
                    role ENUM('ETUDIANT','ADMINISTRATEUR') NOT NULL
                ) ENGINE=InnoDB
                """);

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS etudiant (
                    utilisateur_id INT PRIMARY KEY,
                    numero_etudiant INT NOT NULL UNIQUE,
                    filiere VARCHAR(100) NOT NULL,
                    niveau VARCHAR(80) NOT NULL,
                    CONSTRAINT fk_etudiant_utilisateur FOREIGN KEY (utilisateur_id)
                    REFERENCES utilisateur(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS administrateur (
                    singleton_id TINYINT PRIMARY KEY,
                    utilisateur_id INT NOT NULL UNIQUE,
                    matricule VARCHAR(80) NOT NULL,
                    service VARCHAR(120) NOT NULL,
                    CONSTRAINT chk_admin_singleton CHECK (singleton_id = 1),
                    CONSTRAINT fk_admin_utilisateur FOREIGN KEY (utilisateur_id)
                    REFERENCES utilisateur(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS type_demande (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nom VARCHAR(100) NOT NULL UNIQUE,
                    description VARCHAR(255)
                ) ENGINE=InnoDB
                """);

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS statut_demande (
                    code INT PRIMARY KEY,
                    libelle VARCHAR(50) NOT NULL UNIQUE
                ) ENGINE=InnoDB
                """);

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS demande (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    titre VARCHAR(180) NOT NULL,
                    description TEXT NOT NULL,
                    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    etudiant_id INT NOT NULL,
                    type_demande_id INT NOT NULL,
                    statut_code INT NOT NULL DEFAULT 1,
                    CONSTRAINT fk_demande_etudiant FOREIGN KEY (etudiant_id)
                    REFERENCES etudiant(utilisateur_id),
                    CONSTRAINT fk_demande_type FOREIGN KEY (type_demande_id)
                    REFERENCES type_demande(id),
                    CONSTRAINT fk_demande_statut FOREIGN KEY (statut_code)
                    REFERENCES statut_demande(code)
                ) ENGINE=InnoDB
                """);

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS mise_a_jour (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    demande_id INT NOT NULL,
                    contenu TEXT NOT NULL,
                    date_mise_a_jour TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    ancien_statut INT NOT NULL,
                    nouveau_statut INT NOT NULL,
                    administrateur_id INT NOT NULL,
                    CONSTRAINT fk_maj_demande FOREIGN KEY (demande_id)
                    REFERENCES demande(id) ON DELETE CASCADE,
                    CONSTRAINT fk_maj_ancien FOREIGN KEY (ancien_statut)
                    REFERENCES statut_demande(code),
                    CONSTRAINT fk_maj_nouveau FOREIGN KEY (nouveau_statut)
                    REFERENCES statut_demande(code),
                    CONSTRAINT fk_maj_admin FOREIGN KEY (administrateur_id)
                    REFERENCES administrateur(utilisateur_id)
                ) ENGINE=InnoDB
                """);

            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS notification (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    etudiant_id INT NOT NULL,
                    demande_id INT NOT NULL,
                    message TEXT NOT NULL,
                    date_envoi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    est_lue BOOLEAN NOT NULL DEFAULT FALSE,
                    CONSTRAINT fk_notification_etudiant FOREIGN KEY (etudiant_id)
                    REFERENCES etudiant(utilisateur_id) ON DELETE CASCADE,
                    CONSTRAINT fk_notification_demande FOREIGN KEY (demande_id)
                    REFERENCES demande(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);
        }

        insererDonneesInitiales();
        creerAdministrateurUnique();
    }

    private static void insererDonneesInitiales() throws SQLException {
        try (Connection c = ConnexionBD.getConnection()) {
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT IGNORE INTO statut_demande(code,libelle) VALUES (1,'En attente'),(2,'En cours'),(3,'Acceptée'),(4,'Refusée')")) {
                p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT IGNORE INTO type_demande(nom,description) VALUES " +
                    "('Attestation','Demande d''attestation')," +
                    "('Inscription','Demande liée à l''inscription')," +
                    "('Réclamation','Réclamation administrative')," +
                    "('Autre','Autre demande')")) {
                p.executeUpdate();
            }
        }
    }

    private static void creerAdministrateurUnique() throws SQLException {
        try (Connection c = ConnexionBD.getConnection()) {
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM administrateur")) {
                rs.next();
                if (rs.getInt(1) > 0) return;
            }

            String email = System.getenv().getOrDefault("GSU_ADMIN_EMAIL", "admin@universite.ma");
            String password = System.getenv().getOrDefault("GSU_ADMIN_PASSWORD", "Admin@1234");

            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO utilisateur(nom,prenom,email,mot_de_passe,role) VALUES (?,?,?,?, 'ADMINISTRATEUR')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1, "Administrateur");
                    p.setString(2, "Principal");
                    p.setString(3, email);
                    p.setString(4, password);
                    p.executeUpdate();
                    try (ResultSet keys = p.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("ID administrateur non généré.");
                        id = keys.getInt(1);
                    }
                }
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO administrateur(singleton_id,utilisateur_id,matricule,service) VALUES (1,?,'ADMIN-001','Scolarité')")) {
                    p.setInt(1, id);
                    p.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
