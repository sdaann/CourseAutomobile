package fr.nanterre.course.simulation;

import fr.nanterre.course.modele.Participation;

import java.util.ArrayList;
import java.util.List;

/**
 * PARTIE 2 - Ressource PARTAGÉE entre les threads : l'ordre réel d'arrivée.
 * Protégée par synchronized (session 2) :
 *  - enregistrer() : méthode synchronisée (verrou = this)
 *  - getOrdreArrivee() : bloc synchronisé sur le même objet
 *  => les deux formes servent pour la question « méthode synchronisée vs bloc synchronisé ».
 */
public class ClassementPartage {

    private List<Participation> ordreArrivee;

    public ClassementPartage() {
        this.ordreArrivee = new ArrayList<>();
    }

    /**
     * Enregistre une voiture à son arrivée, une seule fois.
     * Le test (contains) et l'ajout (add) sont dans la MÊME section critique :
     * sinon deux threads pourraient tester en même temps et ajouter deux fois.
     */
    public synchronized void enregistrer(Participation p) {
        if (!ordreArrivee.contains(p)) {
            ordreArrivee.add(p);
            System.out.println(">>> " + p.getVoiture().getNom() + " franchit la ligne d'arrivée en position "
                    + ordreArrivee.size() + " (" + Thread.currentThread().getName() + ")");
        }
    }

    /** Renvoie une COPIE de la liste (on ne donne pas accès à la ressource partagée). */
    public List<Participation> getOrdreArrivee() {
        synchronized (this) {
            return new ArrayList<>(ordreArrivee);
        }
    }
}
