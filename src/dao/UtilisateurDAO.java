package dao;

import database.ConnexionBD;
import model.administrateur;
import model.etudiant;
import model.utilisateur;

import java.sql.*;

public class UtilisateurDAO {

    public utilisateur authentifier(String email, String motDePasse) throws SQLException {
        String sql = """
            SELECT u.id,u.nom,u.prenom,u.email,u.mot_de_passe,u.role,
                   e.numero_etudiant,e.filiere,e.niveau,
                   a.matricule,a.service
            FROM utilisateur u
            LEFT JOIN etudiant e ON e.utilisateur_id=u.id
            LEFT JOIN administrateur a ON a.utilisateur_id=u.id
            WHERE u.email=? AND u.mot_de_passe=?
            """;
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, email.trim());
            p.setString(2, motDePasse);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                int id = r.getInt("id");
                String nom = r.getString("nom");
                String prenom = r.getString("prenom");
                String mail = r.getString("email");
                String mdp = r.getString("mot_de_passe");
                if ("ETUDIANT".equals(r.getString("role"))) {
                    return new etudiant(id, nom, prenom, mail, mdp,
                        r.getInt("numero_etudiant"), r.getString("filiere"), r.getString("niveau"));
                }
                return new administrateur(id, nom, prenom, mail, mdp,
                    r.getString("matricule"), r.getString("service"));
            }
        }
    }

    public void inscrireEtudiant(etudiant e) throws SQLException {
        String sqlUser = "INSERT INTO utilisateur(nom,prenom,email,mot_de_passe,role) VALUES (?,?,?,?, 'ETUDIANT')";
        String sqlStudent = "INSERT INTO etudiant(utilisateur_id,numero_etudiant,filiere,niveau) VALUES (?,?,?,?)";
        try (Connection c = ConnexionBD.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement p = c.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1, e.getNom());
                    p.setString(2, e.getPrenom());
                    p.setString(3, e.getEmail().trim());
                    p.setString(4, e.getMotDePasse());
                    p.executeUpdate();
                    try (ResultSet keys = p.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("ID étudiant non généré.");
                        id = keys.getInt(1);
                    }
                }
                try (PreparedStatement p = c.prepareStatement(sqlStudent)) {
                    p.setInt(1, id);
                    p.setInt(2, e.getNumeroEtudiant());
                    p.setString(3, e.getFiliere());
                    p.setString(4, e.getNiveau());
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

    public administrateur recupererAdministrateur() throws SQLException {
        String sql = """
            SELECT u.id,u.nom,u.prenom,u.email,u.mot_de_passe,a.matricule,a.service
            FROM administrateur a JOIN utilisateur u ON u.id=a.utilisateur_id
            WHERE a.singleton_id=1
            """;
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            if (!r.next()) return null;
            return new administrateur(r.getInt("id"), r.getString("nom"),
                r.getString("prenom"), r.getString("email"), r.getString("mot_de_passe"),
                r.getString("matricule"), r.getString("service"));
        }
    }
}
