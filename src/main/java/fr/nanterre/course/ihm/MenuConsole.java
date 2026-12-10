package fr.nanterre.course.ihm;

import fr.nanterre.course.modele.Resultat;
import fr.nanterre.course.modele.Voiture;
import fr.nanterre.course.service.ApplicationCourse;
import fr.nanterre.course.simulation.SimulationPool;
import fr.nanterre.course.simulation.SimulationSequentielle;
import fr.nanterre.course.simulation.SimulationThreads;
import fr.nanterre.course.simulation.StrategieSimulation;

import java.util.List;
import java.util.Scanner;

/**
 * Interface console : affiche le menu, lit les saisies, appelle ApplicationCourse.
 * Aucun calcul métier ici. Toutes les erreurs métier sont attrapées ici et
 * affichées avec e.getMessage() (F5 : messages explicites).
 */
public class MenuConsole {

    private static final long DELAI_MS = 500;      // délai entre deux déplacements (partie 2)
    private static final int TAILLE_POOL = 3;      // taille du pool (partie 2, exercice 4)

    private ApplicationCourse app;
    private Scanner scanner;

    public MenuConsole(ApplicationCourse app) {
        this.app = app;
        this.scanner = new Scanner(System.in);
    }

    /** Boucle principale du menu. */
    public void lancer() {
        int choix;
        do {
            afficherMenu();
            choix = lireEntier("Votre choix : ");
            try {
                switch (choix) {
                    case 1 -> ajouterVoiture();
                    case 2 -> afficherVoitures();
                    case 3 -> rechercherVoiture();
                    case 4 -> modifierVoiture();
                    case 5 -> supprimerVoiture();
                    case 6 -> creerCourse();
                    case 7 -> demarrerCourse();
                    case 8 -> System.out.println(app.getDernierResultat());
                    case 0 -> System.out.println("Au revoir !");
                    default -> System.out.println("Choix invalide : tapez un nombre entre 0 et 8.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        } while (choix != 0);
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println(" GESTION DE COURSES AUTOMOBILES");
        System.out.println("=========================================");
        System.out.println("1. Ajouter une voiture");
        System.out.println("2. Afficher les voitures");
        System.out.println("3. Rechercher une voiture");
        System.out.println("4. Modifier une voiture");
        System.out.println("5. Supprimer une voiture");
        System.out.println("6. Créer et configurer une course");
        System.out.println("7. Démarrer une course");
        System.out.println("8. Consulter les résultats");
        System.out.println("0. Quitter");
        System.out.println("=========================================");
    }

    // ===================== Actions du menu =====================

    private void ajouterVoiture() {
        int id = lireEntier("Identifiant : ");
        String nom = lireTexte("Nom : ");
        String marque = lireTexte("Marque : ");
        double vitesse = lireReel("Vitesse (km par tour) : ");
        app.ajouterVoiture(id, nom, marque, vitesse);
        System.out.println("Voiture ajoutée.");
    }

    private void afficherVoitures() {
        List<Voiture> voitures = app.listerVoitures();
        if (voitures.isEmpty()) {
            System.out.println("Aucune voiture enregistrée.");
            return;
        }
        System.out.println("Voitures enregistrées (" + voitures.size() + ") :");
        for (Voiture v : voitures) {
            System.out.println("  " + v);
        }
    }

    private void rechercherVoiture() {
        int id = lireEntier("Identifiant de la voiture : ");
        System.out.println(app.rechercherVoiture(id));
    }

    private void modifierVoiture() {
        int id = lireEntier("Identifiant de la voiture à modifier : ");
        Voiture v = app.rechercherVoiture(id);      // erreur immédiate si elle n'existe pas
        System.out.println("Actuellement : " + v);
        String nom = lireTexte("Nouveau nom : ");
        String marque = lireTexte("Nouvelle marque : ");
        double vitesse = lireReel("Nouvelle vitesse : ");
        app.modifierVoiture(id, nom, marque, vitesse);
        System.out.println("Voiture modifiée.");
    }

    private void supprimerVoiture() {
        int id = lireEntier("Identifiant de la voiture à supprimer : ");
        app.supprimerVoiture(id);
        System.out.println("Voiture supprimée.");
    }

    private void creerCourse() {
        int id = lireEntier("Identifiant de la course : ");
        String nom = lireTexte("Nom de la course : ");
        double distance = lireReel("Distance totale (km) : ");
        app.creerCourse(id, nom, distance);
        System.out.println("Course créée (elle remplace la précédente).");

        afficherVoitures();
        System.out.println("Inscrivez les voitures une par une (0 pour terminer).");
        int idVoiture = lireEntier("Identifiant de la voiture : ");
        while (idVoiture != 0) {
            try {
                app.inscrireVoiture(idVoiture);
                System.out.println("Voiture inscrite.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());   // on continue l'inscription
            }
            idVoiture = lireEntier("Identifiant de la voiture (0 pour terminer) : ");
        }
        System.out.println(app.getCourseCourante());
    }

    private void demarrerCourse() {
        System.out.println(app.getCourseCourante());
        System.out.println("Mode de simulation :");
        System.out.println("  1. Séquentiel (tour par tour)");
        System.out.println("  2. Concurrent (un thread par voiture)");
        System.out.println("  3. Concurrent (pool de " + TAILLE_POOL + " threads)");
        int mode = lireEntier("Votre choix : ");
        StrategieSimulation strategie;
        switch (mode) {
            case 1 -> strategie = new SimulationSequentielle();
            case 2 -> strategie = new SimulationThreads(DELAI_MS);
            case 3 -> strategie = new SimulationPool(TAILLE_POOL, DELAI_MS);
            default -> {
                System.out.println("Mode invalide : course non démarrée.");
                return;
            }
        }
        Resultat r = app.demarrerCourse(strategie);
        System.out.println(r);
    }

    // ===================== Saisies contrôlées (F5) =====================

    /** Redemande tant que la saisie n'est pas un entier. */
    private int lireEntier(String message) {
        while (true) {
            System.out.print(message);
            if (!scanner.hasNextLine()) {          // fin de l'entrée (Ctrl+D, Docker sans -it)
                System.out.println();
                return 0;
            }
            String ligne = scanner.nextLine().trim();
            try {
                return Integer.parseInt(ligne);
            } catch (NumberFormatException e) {
                System.out.println("Saisie invalide : entrez un nombre entier.");
            }
        }
    }

    /** Redemande tant que la saisie n'est pas un nombre (accepte 12,5 et 12.5). */
    private double lireReel(String message) {
        while (true) {
            System.out.print(message);
            if (!scanner.hasNextLine()) {
                System.out.println();
                return 0;
            }
            String ligne = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(ligne);
            } catch (NumberFormatException e) {
                System.out.println("Saisie invalide : entrez un nombre (ex. 12.5).");
            }
        }
    }

    private String lireTexte(String message) {
        System.out.print(message);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }
}
