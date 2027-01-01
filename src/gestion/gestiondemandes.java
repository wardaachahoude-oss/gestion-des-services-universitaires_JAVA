package gestion;

import model.Demande;
import model.StatutDemande;
import exceptions.DemandeIntrouvableException;
import java.util.ArrayList;

public class gestiondemandes {
    private final GestionGenerique<Demande> gestion = new GestionGenerique<>();

    public void ajouterDemande(Demande d) { gestion.ajouter(d); }

    public Demande rechercherDemande(int id) throws DemandeIntrouvableException {
        for (Demande d : gestion.getListe()) if (d.getId() == id) return d;
        throw new DemandeIntrouvableException("Demande " + id + " introuvable.");
    }

    public boolean supprimerDemande(int id) throws DemandeIntrouvableException {
        return gestion.supprimer(rechercherDemande(id));
    }

    public boolean modifierStatut(int id, StatutDemande statut) throws DemandeIntrouvableException {
        rechercherDemande(id).setStatutDemande(statut);
        return true;
    }

    public ArrayList<Demande> getDemandes() { return gestion.getListe(); }
}
