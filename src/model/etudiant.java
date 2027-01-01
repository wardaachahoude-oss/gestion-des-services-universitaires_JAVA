package model;

import java.util.ArrayList;
import interfaces.Authentifiable;
import interfaces.Notifiable;
import gestion.gestiondemandes;

public class etudiant extends utilisateur implements Authentifiable, Notifiable {
    private int numeroEtudiant;
    private String filiere;
    private String niveau;
    private final ArrayList<Notification> notifications = new ArrayList<>();

    public etudiant(int id, String nom, String prenom, String email, String motDePasse,
                    int numeroEtudiant, String filiere, String niveau) {
        super(id, nom, prenom, email, motDePasse);
        this.numeroEtudiant = numeroEtudiant;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    public int getNumeroEtudiant() { return numeroEtudiant; }
    public void setNumeroEtudiant(int numeroEtudiant) { this.numeroEtudiant = numeroEtudiant; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    @Override public void seConnecter() { System.out.println("Connexion étudiant : " + getEmail()); }
    @Override public void seDeconnecter() { System.out.println("Déconnexion étudiant."); }

    public void envoyerDemande(Demande demande, gestiondemandes gestion) {
        if (demande == null) throw new IllegalArgumentException("Demande obligatoire.");
        gestion.ajouterDemande(demande);
    }

    public void consulterDemandes(gestiondemandes gestion) {
        for (Demande d : gestion.getDemandes()) if (d.getEtudiant().getId() == getId()) d.afficherDemande();
    }

    @Override public void recevoirNotification(Notification notification) { notifications.add(notification); }
    @Override public void consulterNotifications() {
        for (Notification n : notifications) n.afficherNotification();
    }

    @Override public void afficherInformations() {
        System.out.println("Étudiant : " + getNom() + " " + getPrenom()
            + " | Filière : " + filiere + " | Niveau : " + niveau);
    }
}
