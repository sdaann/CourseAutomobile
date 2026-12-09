package fr.nanterre.course.modele;

import java.util.Comparator;

/**
 * F4 - Règle de départage du classement (mode séquentiel) :
 *   1) le tour d'arrivée (nbTours, le plus petit d'abord)
 *   2) puis le temps théorique = distance totale / vitesse (le plus petit d'abord)
 *   3) puis l'identifiant de la voiture (le plus petit d'abord)
 * Comparator est cité dans le cours Design Patterns comme exemple du pattern Stratégie.
 * Utilisation : liste.sort(new ComparateurArrivee(distanceTotale));
 */
public class ComparateurArrivee implements Comparator<Participation> {

    private double distanceTotale;

    public ComparateurArrivee(double distanceTotale) {
        this.distanceTotale = distanceTotale;
    }

    /** < 0 si a passe avant b, > 0 si b passe avant a, 0 si égalité. */
    @Override
    public int compare(Participation a, Participation b) {
        if (a.getNbTours() != b.getNbTours()) {
            return Integer.compare(a.getNbTours(), b.getNbTours());
        }
        double ta = a.getTempsTheorique(distanceTotale);
        double tb = b.getTempsTheorique(distanceTotale);
        if (ta != tb) {
            return Double.compare(ta, tb);
        }
        return Integer.compare(a.getVoiture().getId(), b.getVoiture().getId());
    }
}
