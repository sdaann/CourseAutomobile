package fr.nanterre.course.simulation;

import fr.nanterre.course.modele.Participation;

/**
 * PARTIE 2 - La tâche d'UNE voiture (imposée par le sujet : implements Runnable).
 * Chaque tâche ne modifie que SA Participation ; la seule donnée partagée
 * est le ClassementPartage, protégé par synchronized.
 */
public class VoitureRunnable implements Runnable {

    private Participation participation;
    private double distanceTotale;
    private long delaiMs;                    // délai fixe, identique pour toutes (ex. 500 ms)
    private ClassementPartage classement;    // ressource partagée

    public VoitureRunnable(Participation p, double distanceTotale,
                           long delaiMs, ClassementPartage classement) {
        this.participation = p;
        this.distanceTotale = distanceTotale;
        this.delaiMs = delaiMs;
        this.classement = classement;
    }

    @Override
    public void run() {
        String nom = participation.getVoiture().getNom();
        while (!participation.estArrivee()) {
            participation.avancer(distanceTotale);
            System.out.printf("[%s] %-12s %7.1f / %.1f km%n", Thread.currentThread().getName(),
                    nom, participation.getDistanceParcourue(), distanceTotale);
            if (participation.estArrivee()) {
                classement.enregistrer(participation);
            } else {
                try {
                    Thread.sleep(delaiMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();   // comme dans le cours (session 3)
                    return;
                }
            }
        }
    }
}
