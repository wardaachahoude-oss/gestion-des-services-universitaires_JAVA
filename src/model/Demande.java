package model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Demande {
    private int id;
    private String titre;
    private String description;
    private LocalDate dateCreation;
    private StatutDemande statut;
    private etudiant etudiant;
    private typedeDemande typeDemande;
    private final ArrayList<MiseAJour> historique = new ArrayList<>();

    public Demande(int id, String titre, String description, etudiant etudiant, typedeDemande typeDemande) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.etudiant = etudiant;
        this.typeDemande = typeDemande;
        this.dateCreation = LocalDate.now();
        this.statut = new StatutDemande(1, "En attente");
    }

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public LocalDate getDateCreation() { return dateCreation; }
    public StatutDemande getStatut() { return statut; }
    public etudiant getEtudiant() { return etudiant; }
    public typedeDemande getTypeDemande() { return typeDemande; }
    public ArrayList<MiseAJour> getHistorique() { return historique; }
    public void setStatutDemande(StatutDemande statut) {
        if (statut == null) throw new IllegalArgumentException("Statut obligatoire.");
        this.statut = statut;
    }
    public void ajouterMiseAJour(MiseAJour miseAJour) { historique.add(miseAJour); }

    public void afficherHistorique() {
        for (MiseAJour m : historique) m.afficherMiseAJour();
    }

    public void afficherDemande() {
        System.out.println("ID : " + id + " | Titre : " + titre + " | Description : " + description
            + " | Date : " + dateCreation + " | Statut : " + statut
            + " | Type : " + typeDemande.getNom() + " | Étudiant : " + etudiant.getNom());
    }
}
