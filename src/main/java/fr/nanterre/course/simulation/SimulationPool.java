package fr.nanterre.course.simulation;

import fr.nanterre.course.modele.Course;
import fr.nanterre.course.modele.Participation;
import fr.nanterre.course.modele.Resultat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PARTIE 2 (exercice 4) - Pool fixe de threads (session 4 : ExecutorService).
 * Avec plus de voitures que de threads, les tâches en trop attendent dans la file :
 * elles ne démarrent que lorsqu'un thread du pool se libère.
 */
public class SimulationPool implements StrategieSimulation {

    private int nbThreads;    // 3 dans le sujet
    private long delaiMs;

    public SimulationPool(int nbThreads, long delaiMs) {
        if (nbThreads <= 0) {
            throw new IllegalArgumentException("Le pool doit contenir au moins un thread.");
        }
        this.nbThreads = nbThreads;
        this.delaiMs = delaiMs;
    }

    @Override
    public Resultat simuler(Course course) {
        System.out.println(">>> Départ de la course " + course.getNom()
                + " - mode concurrent (pool de " + nbThreads + " threads)");
        ClassementPartage classement = new ClassementPartage();
        ExecutorService es = Executors.newFixedThreadPool(nbThreads);

        for (Participation p : course.getParticipations()) {
            es.execute(new VoitureRunnable(p, course.getDistanceTotale(), delaiMs, classement));
        }
        es.shutdown();                                   // plus de nouvelles tâches acceptées
        try {
            es.awaitTermination(1, TimeUnit.HOURS);      // attendre la fin de toutes les tâches
        } catch (InterruptedException e) {
            es.shutdownNow();
            Thread.currentThread().interrupt();
        }
        return new Resultat(course, classement.getOrdreArrivee(), SimulationThreads.nbToursMax(course));
    }
}
