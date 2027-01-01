package fichiers;

import java.io.*;
import java.util.List;
import model.Demande;

/**
 * Export texte pédagogique. La persistance principale de l'application est MySQL/JDBC.
 */
public class GestionFichiers {
    private final String cheminFichier;

    public GestionFichiers(String cheminFichier) { this.cheminFichier = cheminFichier; }

    public void creerFichier() throws IOException {
        File fichier = new File(cheminFichier);
        File parent = fichier.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Impossible de créer le dossier " + parent);
        }
        if (!fichier.exists() && !fichier.createNewFile()) {
            throw new IOException("Impossible de créer le fichier.");
        }
    }

    public void exporterDemandes(List<Demande> demandes) throws IOException {
        creerFichier();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cheminFichier))) {
            writer.write("id;titre;description;date;etudiant;type;statut");
            writer.newLine();
            for (Demande d : demandes) {
                writer.write(d.getId() + ";" + nettoyer(d.getTitre()) + ";"
                    + nettoyer(d.getDescription()) + ";" + d.getDateCreation() + ";"
                    + d.getEtudiant().getId() + ";" + d.getTypeDemande().getNom() + ";"
                    + d.getStatut().getLibelle());
                writer.newLine();
            }
        }
    }

    private String nettoyer(String valeur) {
        return valeur == null ? "" : valeur.replace(";", ",").replace("\n", " ");
    }
}
