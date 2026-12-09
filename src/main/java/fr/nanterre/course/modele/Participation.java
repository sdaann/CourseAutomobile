package fr.nanterre.course.modele;

/**
 * Une voiture DANS une course : l'état propre à cette course.
 * Choix justifié dans le diagramme : distance, tours et arrivée repartent
 * à zéro à chaque course, et en partie 2 chaque thread ne modifie que
 * SA Participation (pas de ressource partagée ici).
 */
public class Participation {

    private Voiture voiture;
    private double distanceParcourue;   // initialisée à 0
    private int nbTours;                // nombre de tours effectués (= tours pour finir une fois arrivée)
    private boolean arrivee;

    public Participation(Voiture voiture) {
        this.voiture = voiture;
        this.distanceParcourue = 0;
        this.nbTours = 0;
        this.arrivee = false;
    }

    /**
     * F3 : fait avancer la voiture d'un tour.
     * - une voiture arrivée ne progresse plus ;
     * - la distance est plafonnée à la distance totale.
     */
    public void avancer(double distanceTotale) {
        if (arrivee) {
            return;
        }
        distanceParcourue += voiture.getVitesse();
        nbTours++;
        if (distanceParcourue >= distanceTotale) {
            distanceParcourue = distanceTotale;
            arrivee = true;
        }
    }

    public boolean estArrivee() { return arrivee; }

    /** F4 : temps d'arrivée théorique = distance totale / vitesse (en tours). */
    public double getTempsTheorique(double distanceTotale) {
        return distanceTotale / voiture.getVitesse();
    }

    public Voiture getVoiture() { return voiture; }
    public double getDistanceParcourue() { return distanceParcourue; }
    public int getNbTours() { return nbTours; }
}
