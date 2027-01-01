package model;

import java.time.LocalDateTime;

public class MiseAJour {
    private int id;
    private String contenu;
    private LocalDateTime dateMiseAJour;
    private StatutDemande ancienStatut;
    private StatutDemande nouveauStatut;
    private administrateur administrateur;

    public MiseAJour(int id, String contenu, StatutDemande ancienStatut,
                     StatutDemande nouveauStatut, administrateur administrateur) {
        this.id = id; this.contenu = contenu; this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut; this.administrateur = administrateur;
        this.dateMiseAJour = LocalDateTime.now();
    }
    public int getId() { return id; }
    public String getContenu() { return contenu; }
    public LocalDateTime getDateMiseAJour() { return dateMiseAJour; }
    public StatutDemande getAncienStatut() { return ancienStatut; }
    public StatutDemande getNouveauStatut() { return nouveauStatut; }
    public administrateur getAdministrateur() { return administrateur; }
    public void afficherMiseAJour() {
        System.out.println("Mise à jour : " + contenu + " | Date : " + dateMiseAJour
            + " | Ancien statut : " + ancienStatut + " | Nouveau statut : " + nouveauStatut
            + " | Administrateur : " + administrateur.getNom());
    }
}
