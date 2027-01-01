package gestion;

import java.util.ArrayList;
import model.utilisateur;
import exceptions.UtilisateurIntrouvableException;

public class gestionutilisateur {
    private final GestionGenerique<utilisateur> gestion = new GestionGenerique<>();

    public void ajouterUtilisateur(utilisateur u) { gestion.ajouter(u); }

    public utilisateur rechercherUtilisateur(int id) throws UtilisateurIntrouvableException {
        for (utilisateur u : gestion.getListe()) if (u.getId() == id) return u;
        throw new UtilisateurIntrouvableException("Utilisateur " + id + " introuvable.");
    }

    public boolean supprimerUtilisateur(int id) throws UtilisateurIntrouvableException {
        return gestion.supprimer(rechercherUtilisateur(id));
    }

    public void afficherUtilisateurs() {
        for (utilisateur u : gestion.getListe()) u.afficherInformations();
    }

    public ArrayList<utilisateur> getUtilisateurs() { return gestion.getListe(); }
}
