package fr.nanterre.course.service;

import fr.nanterre.course.modele.Voiture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * F1 - Stocke les voitures, indexées par identifiant.
 * Agrégation ◇ : une voiture supprimée peut encore apparaître dans le dernier résultat.
 */
public class GestionnaireVoitures {

    private Map<Integer, Voiture> voitures;

    public GestionnaireVoitures() {
        this.voitures = new HashMap<>();
    }

    /** F1/F5 : ajoute une voiture ; refuse un identifiant déjà utilisé. */
    public void ajouter(Voiture v) {
        if (existe(v.getId())) {
            throw new IllegalArgumentException("L'identifiant " + v.getId() + " est déjà utilisé.");
        }
        voitures.put(v.getId(), v);
    }

    /** F1 : recherche par identifiant ; erreur si introuvable. */
    public Voiture rechercher(int id) {
        Voiture v = voitures.get(id);
        if (v == null) {
            throw new IllegalArgumentException("Aucune voiture avec l'identifiant " + id + ".");
        }
        return v;
    }

    /** F1 : liste des voitures triée par identifiant (copie, pour ne pas exposer la Map). */
    public List<Voiture> lister() {
        List<Voiture> liste = new ArrayList<>(voitures.values());
        liste.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        return liste;
    }

    /** F1 : suppression (la vérification "voiture engagée" est faite par ApplicationCourse). */
    public void supprimer(int id) {
        rechercher(id);           // lève l'erreur si la voiture n'existe pas
        voitures.remove(id);
    }

    public boolean existe(int id) {
        return voitures.containsKey(id);
    }
}
