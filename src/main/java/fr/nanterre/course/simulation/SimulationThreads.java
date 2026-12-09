package fr.nanterre.course.simulation;

import fr.nanterre.course.modele.Course;
import fr.nanterre.course.modele.Participation;
import fr.nanterre.course.modele.Resultat;

import java.util.ArrayList;
import java.util.List;

/**
 * PARTIE 2 (exercices 1 à 3) - Un thread par voiture, start() puis join().
 * Classement = ordre RÉEL d'arrivée (peut différer de la partie 1 pour des ex æquo).
 */
public class SimulationThreads implements StrategieSimulation {

    private long delaiMs;

    public SimulationThreads(long delaiMs) {
        this.delaiMs = delaiMs;
    }

    @Override
    public Resultat simuler(Course course) {
        System.out.println(">>> Départ de la course " + course.getNom()
                + " - mode concurrent (un thread par voiture)");
        ClassementPartage classement = new ClassementPartage();
        List<Thread> threads = new ArrayList<>();

        for (Participation p : course.getParticipations()) {
            Thread t = new Thread(new VoitureRunnable(p, course.getDistanceTotale(), delaiMs, classement),
                    "Thread-" + p.getVoiture().getNom());
            threads.add(t);
        }
        for (Thread t : threads) {
            t.start();          // start() et non run() : sinon tout s'exécute dans le thread main
        }
        for (Thread t : threads) {
            try {
                t.join();       // le main attend la fin de chaque voiture avant le classement
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return new Resultat(course, classement.getOrdreArrivee(), nbToursMax(course));
    }

    /** Nombre total de tours = celui de la voiture la plus lente. */
    static int nbToursMax(Course course) {
        int max = 0;
        for (Participation p : course.getParticipations()) {
            if (p.getNbTours() > max) {
                max = p.getNbTours();
            }
        }
        return max;
    }
}
