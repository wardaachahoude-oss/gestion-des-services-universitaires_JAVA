package dao;

import database.ConnexionBD;
import model.Demande;
import model.MiseAJour;
import model.Notification;
import model.StatutDemande;
import model.administrateur;
import model.etudiant;
import model.typedeDemande;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DemandeDAO {

    public List<typedeDemande> listerTypes() throws SQLException {
        List<typedeDemande> types = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT id,nom,description FROM type_demande ORDER BY nom");
             ResultSet r = p.executeQuery()) {
            while (r.next()) types.add(new typedeDemande(r.getInt("id"), r.getString("nom"), r.getString("description")));
        }
        return types;
    }

    public void ajouter(Demande d) throws SQLException {
        String sql = "INSERT INTO demande(titre,description,etudiant_id,type_demande_id,statut_code) VALUES (?,?,?,?,1)";
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, d.getTitre());
            p.setString(2, d.getDescription());
            p.setInt(3, d.getEtudiant().getId());
            p.setInt(4, d.getTypeDemande().getId());
            p.executeUpdate();
        }
    }

    public List<Demande> listerToutes() throws SQLException {
        return lister("WHERE 1=1", -1);
    }

    public List<Demande> listerParEtudiant(int etudiantId) throws SQLException {
        return lister("WHERE d.etudiant_id=?", etudiantId);
    }

    private List<Demande> lister(String clause, int id) throws SQLException {
        String sql = """
            SELECT d.id,d.titre,d.description,d.date_creation,d.statut_code,
                   u.id AS etu_id,u.nom,u.prenom,u.email,u.mot_de_passe,
                   e.numero_etudiant,e.filiere,e.niveau,
                   t.id AS type_id,t.nom AS type_nom,t.description AS type_description,
                   s.libelle
            FROM demande d
            JOIN etudiant e ON e.utilisateur_id=d.etudiant_id
            JOIN utilisateur u ON u.id=e.utilisateur_id
            JOIN type_demande t ON t.id=d.type_demande_id
            JOIN statut_demande s ON s.code=d.statut_code
            """ + clause + " ORDER BY d.date_creation DESC";
        List<Demande> demandes = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            if (id >= 0) p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    etudiant etu = new etudiant(r.getInt("etu_id"), r.getString("nom"),
                        r.getString("prenom"), r.getString("email"), r.getString("mot_de_passe"),
                        r.getInt("numero_etudiant"), r.getString("filiere"), r.getString("niveau"));
                    typedeDemande type = new typedeDemande(r.getInt("type_id"),
                        r.getString("type_nom"), r.getString("type_description"));
                    Demande d = new Demande(r.getInt("id"), r.getString("titre"),
                        r.getString("description"), etu, type);
                    d.setStatutDemande(new StatutDemande(r.getInt("statut_code"), r.getString("libelle")));
                    demandes.add(d);
                }
            }
        }
        return demandes;
    }

    public void traiter(int demandeId, StatutDemande nouveau, String commentaire,
                        administrateur admin) throws SQLException {
        String select = "SELECT etudiant_id,statut_code FROM demande WHERE id=? FOR UPDATE";
        try (Connection c = ConnexionBD.getConnection()) {
            c.setAutoCommit(false);
            try {
                int etudiantId;
                int ancienCode;
                try (PreparedStatement p = c.prepareStatement(select)) {
                    p.setInt(1, demandeId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new SQLException("Demande introuvable.");
                        etudiantId = r.getInt("etudiant_id");
                        ancienCode = r.getInt("statut_code");
                    }
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE demande SET statut_code=? WHERE id=?")) {
                    p.setInt(1, nouveau.getCode());
                    p.setInt(2, demandeId);
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO mise_a_jour(demande_id,contenu,ancien_statut,nouveau_statut,administrateur_id) VALUES (?,?,?,?,?)")) {
                    p.setInt(1, demandeId);
                    p.setString(2, commentaire);
                    p.setInt(3, ancienCode);
                    p.setInt(4, nouveau.getCode());
                    p.setInt(5, admin.getId());
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO notification(etudiant_id,demande_id,message) VALUES (?,?,?)")) {
                    p.setInt(1, etudiantId);
                    p.setInt(2, demandeId);
                    p.setString(3, "Votre demande #" + demandeId + " est maintenant : " + nouveau.getLibelle() + ". " + commentaire);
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

    public List<MiseAJour> historique(int demandeId) throws SQLException {
        String sql = """
            SELECT m.id,m.contenu,m.date_mise_a_jour,m.ancien_statut,m.nouveau_statut,
                   a.utilisateur_id,u.nom,u.prenom,
                   s1.libelle AS ancien_libelle,s2.libelle AS nouveau_libelle
            FROM mise_a_jour m
            JOIN administrateur a ON a.utilisateur_id=m.administrateur_id
            JOIN utilisateur u ON u.id=a.utilisateur_id
            JOIN statut_demande s1 ON s1.code=m.ancien_statut
            JOIN statut_demande s2 ON s2.code=m.nouveau_statut
            WHERE m.demande_id=? ORDER BY m.date_mise_a_jour DESC
            """;
        List<MiseAJour> liste = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, demandeId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    administrateur admin = new administrateur(r.getInt("utilisateur_id"),
                        r.getString("nom"), r.getString("prenom"), "", "", "", "");
                    liste.add(new MiseAJour(r.getInt("id"), r.getString("contenu"),
                        new StatutDemande(r.getInt("ancien_statut"), r.getString("ancien_libelle")),
                        new StatutDemande(r.getInt("nouveau_statut"), r.getString("nouveau_libelle")),
                        admin));
                }
            }
        }
        return liste;
    }

    public List<Notification> notifications(int etudiantId) throws SQLException {
        String sql = """
            SELECT n.id,n.message,n.date_envoi,n.est_lue,u.id AS uid,u.nom,u.prenom,u.email,
                   u.mot_de_passe,e.numero_etudiant,e.filiere,e.niveau
            FROM notification n
            JOIN etudiant e ON e.utilisateur_id=n.etudiant_id
            JOIN utilisateur u ON u.id=e.utilisateur_id
            WHERE n.etudiant_id=? ORDER BY n.date_envoi DESC
            """;
        List<Notification> liste = new ArrayList<>();
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, etudiantId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    etudiant etu = new etudiant(r.getInt("uid"), r.getString("nom"),
                        r.getString("prenom"), r.getString("email"), r.getString("mot_de_passe"),
                        r.getInt("numero_etudiant"), r.getString("filiere"), r.getString("niveau"));
                    Notification n = new Notification(r.getInt("id"), r.getString("message"), etu);
                    if (r.getBoolean("est_lue")) n.marquerCommeLue();
                    liste.add(n);
                }
            }
        }
        return liste;
    }

    public void marquerNotificationLue(int id) throws SQLException {
        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE notification SET est_lue=TRUE WHERE id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
