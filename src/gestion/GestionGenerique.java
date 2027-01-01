package gestion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestionGenerique<T> {
    private final ArrayList<T> liste = new ArrayList<>();

    public void ajouter(T element) {
        if (element == null) throw new IllegalArgumentException("Élément null interdit.");
        liste.add(element);
    }

    public boolean supprimer(T element) { return liste.remove(element); }
    public ArrayList<T> getListe() { return liste; }
    public int nombreElements() { return liste.size(); }
    public List<T> lectureSeule() { return Collections.unmodifiableList(liste); }

    public void afficher() {
        for (T element : liste) System.out.println(element);
    }
}
