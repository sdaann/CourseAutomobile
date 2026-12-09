package fr.nanterre.course.ihm;

import fr.nanterre.course.service.ApplicationCourse;
import fr.nanterre.course.simulation.SimulationPool;
import fr.nanterre.course.simulation.SimulationSequentielle;
import fr.nanterre.course.simulation.SimulationThreads;
import fr.nanterre.course.simulation.StrategieSimulation;

/**
 * Point d'entrée.
 *   java -cp build/classes fr.nanterre.course.ihm.Main                -> menu console
 *   java -cp build/classes fr.nanterre.course.ihm.Main --auto         -> mode automatique (séquentiel)
 *   java -cp build/classes fr.nanterre.course.ihm.Main --auto threads -> partie 2, un thread par voiture
 *   java -cp build/classes fr.nanterre.course.ihm.Main --auto pool    -> partie 2, pool de 3 threads
 * Le mode automatique (sans saisie) est utilisé par Jenkins et Docker (partie 3).
 */
public class Main {

    public static void main(String[] args) {
        ApplicationCourse app = new ApplicationCourse();
        if (args.length > 0 && args[0].equals("--auto")) {
            String mode = (args.length > 1) ? args[1] : "sequentiel";
            lancerModeAutomatique(app, mode);
        } else {
            new MenuConsole(app).lancer();
        }
    }

    /** Jeu de données prédéfini : aucune saisie utilisateur. */
    private static void lancerModeAutomatique(ApplicationCourse app, String mode) {
        System.out.println("=== MODE AUTOMATIQUE (" + mode + ") ===");
        try {
            app.ajouterVoiture(1, "Ferrari", "Ferrari", 20);
            app.ajouterVoiture(2, "BMW", "BMW", 15);
            app.ajouterVoiture(3, "Renault", "Renault", 10);
            app.ajouterVoiture(4, "Peugeot", "Peugeot", 12);
            app.ajouterVoiture(5, "Audi", "Audi", 18);

            app.creerCourse(1, "Grand Prix", 100);
            for (int id = 1; id <= 5; id++) {
                app.inscrireVoiture(id);
            }
            System.out.println(app.getCourseCourante());

            StrategieSimulation strategie = switch (mode) {
                case "threads" -> new SimulationThreads(200);
                case "pool" -> new SimulationPool(3, 200);
                default -> new SimulationSequentielle();
            };
            System.out.println(app.demarrerCourse(strategie));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
            System.exit(1);    // code d'erreur : Jenkins verra l'échec
        }
    }
}
