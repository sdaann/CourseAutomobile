package fr.nanterre.course.simulation;

import fr.nanterre.course.modele.ComparateurArrivee;
import fr.nanterre.course.modele.Course;
import fr.nanterre.course.modele.Participation;
import fr.nanterre.course.modele.Resultat;

import java.util.ArrayList;
import java.util.List;

/**
 * PARTIE 1 - Simulation séquentielle, tour par tour, sans thread (F3).
 * Classement déterministe, départagé par ComparateurArrivee (F4).
 */
public class SimulationSequentielle implements StrategieSimulation {

    @Override
    public Resultat simuler(Course course) {
        System.out.println(">>> Départ de la course " + course.getNom()
                + " (" + course.getDistanceTotale() + " km) - mode séquentiel");
        int tour = 0;
        while (!course.toutesArrivees()) {        // arrêt quand toutes les voitures sont arrivées
            tour++;
            for (Participation p : course.getParticipations()) {
                p.avancer(course.getDistanceTotale());
            }
            afficherProgression(course, tour);
        }
        List<Participation> classement = new ArrayList<>(course.getParticipations());
        classement.sort(new ComparateurArrivee(course.getDistanceTotale()));
        return new Resultat(course, classement, tour);
    }

    /** F3 : affiche la distance de chaque voiture et signale les arrivées du tour. */
    private void afficherProgression(Course course, int tour) {
        System.out.println("--- Tour " + tour + " ---");
        for (Participation p : course.getParticipations()) {
            String ligne = String.format("  %-12s %7.1f / %.1f km",
                    p.getVoiture().getNom(), p.getDistanceParcourue(), course.getDistanceTotale());
            if (p.estArrivee() && p.getNbTours() == tour) {
                ligne += "  -> ARRIVÉE !";
            } else if (p.estArrivee()) {
                ligne += "  (arrivée)";
            }
            System.out.println(ligne);
        }
    }
}
