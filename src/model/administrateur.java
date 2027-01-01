package model;

import interfaces.Authentifiable;
import gestion.gestiondemandes;
import exceptions.DemandeIntrouvableException;

public class administrateur extends utilisateur implements Authentifiable {
    private String matricule;
    private String service;

    public administrateur(int id, String nom, String prenom, String email, String motDePasse,
                          String matricule, String service) {
        super(id, nom, prenom, email, motDePasse);
        this.matricule = matricule;
        this.service = service;
    }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    @Override public void seConnecter() { System.out.println("Administrateur connecté."); }
    @Override public void seDeconnecter() { System.out.println("Administrateur déconnecté."); }

    public void modifierStatut(Demande demande, StatutDemande nouveauStatut) {
        demande.setStatutDemande(nouveauStatut);
    }

    public void ajouterMiseAJour(Demande demande, MiseAJour miseAJour) {
        demande.ajouterMiseAJour(miseAJour);
    }

    // Méthode métier conservée ; l'enregistrement durable est assuré par DemandeDAO.traiter().
    public void traiterDemande(int idDemande, StatutDemande nouveauStatut, String contenu,
                               int idMiseAJour, int idNotification, gestiondemandes gestion)
                               throws DemandeIntrouvableException {
        Demande demande = gestion.rechercherDemande(idDemande);
        StatutDemande ancien = demande.getStatut();
        modifierStatut(demande, nouveauStatut);
        ajouterMiseAJour(demande, new MiseAJour(idMiseAJour, contenu, ancien, nouveauStatut, this));
        demande.getEtudiant().recevoirNotification(
            new Notification(idNotification, contenu, demande.getEtudiant()));
    }

    @Override public void afficherInformations() {
        System.out.println("Administrateur : " + getNom() + " " + getPrenom()
            + " | Matricule : " + matricule + " | Service : " + service);
    }
}
