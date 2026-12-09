package fr.nanterre.course;

import fr.nanterre.course.modele.ComparateurArrivee;
import fr.nanterre.course.modele.Participation;
import fr.nanterre.course.modele.Resultat;
import fr.nanterre.course.modele.Voiture;
import fr.nanterre.course.service.ApplicationCourse;
import fr.nanterre.course.simulation.SimulationSequentielle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Partie 3 - Tests unitaires JUnit 5 (modèle AAA : Arrange, Act, Assert).
 * Tous les tests portent sur la version SÉQUENTIELLE : aucun ne dépend
 * de l'ordre d'exécution des threads (tests répétables, principe F.I.R.S.T).
 */
class ApplicationCourseTest {

    private ApplicationCourse app;

    @BeforeEach
    void setUp() {                              // état propre avant chaque test
        app = new ApplicationCourse();
    }

    // ---------- 1. Création d'une voiture (F1) ----------
    @Test
    void creationVoiture_ajouteLaVoiture() {
        app.ajouterVoiture(1, "Ferrari", "Ferrari", 20);

        assertEquals(1, app.listerVoitures().size());
        Voiture v = app.rechercherVoiture(1);
        assertEquals("Ferrari", v.getNom());
        assertEquals(20, v.getVitesse(), 0.001);
    }

    // ---------- 2. Progression d'une voiture (F3) ----------
    @Test
    void progression_avanceDeLaVitesseAChaqueTour() {
        Participation p = new Participation(new Voiture(1, "A", "A", 20));

        p.avancer(100);
        p.avancer(100);

        assertEquals(40, p.getDistanceParcourue(), 0.001);
        assertEquals(2, p.getNbTours());
        assertFalse(p.estArrivee());
    }

    // ---------- 3. Détection de l'arrivée (F3) ----------
    @Test
    void detectionArrivee_distancePlafonneeEtPlusDeProgression() {
        Participation p = new Participation(new Voiture(1, "A", "A", 30));

        for (int i = 0; i < 4; i++) {
            p.avancer(100);                     // 30, 60, 90, 120 -> plafonné à 100
        }
        p.avancer(100);                         // déjà arrivée : ne doit plus bouger

        assertTrue(p.estArrivee());
        assertEquals(100, p.getDistanceParcourue(), 0.001);
        assertEquals(4, p.getNbTours());
    }

    // ---------- 4. Validation des données (F5) ----------
    @Test
    void validationDonnees_vitesseNegativeOuNulleRefusee() {
        assertThrows(IllegalArgumentException.class, () -> app.ajouterVoiture(1, "A", "A", -5));
        assertThrows(IllegalArgumentException.class, () -> app.ajouterVoiture(1, "A", "A", 0));
        assertTrue(app.listerVoitures().isEmpty());
    }

    @Test
    void validationDonnees_identifiantEnDoubleRefuse() {
        app.ajouterVoiture(1, "A", "A", 10);

        assertThrows(IllegalArgumentException.class, () -> app.ajouterVoiture(1, "B", "B", 12));
        assertEquals(1, app.listerVoitures().size());
    }

    @Test
    void validationDonnees_distanceNegativeRefusee() {
        assertThrows(IllegalArgumentException.class, () -> app.creerCourse(1, "GP", -100));
    }

    @Test
    void validationDonnees_moinsDeDeuxVoituresRefuse() {
        app.ajouterVoiture(1, "A", "A", 10);
        app.creerCourse(1, "GP", 100);
        app.inscrireVoiture(1);

        assertThrows(IllegalStateException.class, () -> app.demarrerCourse(new SimulationSequentielle()));
    }

    @Test
    void validationDonnees_voitureDejaInscriteRefusee() {
        app.ajouterVoiture(1, "A", "A", 10);
        app.creerCourse(1, "GP", 100);
        app.inscrireVoiture(1);

        assertThrows(IllegalStateException.class, () -> app.inscrireVoiture(1));
    }

    @Test
    void voitureEngagee_modificationEtSuppressionInterdites() {
        app.ajouterVoiture(1, "A", "A", 10);
        app.ajouterVoiture(2, "B", "B", 12);
        app.creerCourse(1, "GP", 100);
        app.inscrireVoiture(1);

        assertThrows(IllegalStateException.class, () -> app.modifierVoiture(1, "X", "X", 50));
        assertThrows(IllegalStateException.class, () -> app.supprimerVoiture(1));
        app.supprimerVoiture(2);                // non inscrite : autorisé
        assertEquals(1, app.listerVoitures().size());
    }

    // ---------- 5. Cohérence du classement (F4) ----------
    @Test
    void classement_coherentAvecLesVitesses() {
        app.ajouterVoiture(1, "Rapide", "A", 20);
        app.ajouterVoiture(2, "Moyenne", "B", 15);
        app.ajouterVoiture(3, "Lente", "C", 10);
        app.creerCourse(1, "GP", 100);
        app.inscrireVoiture(3);                 // inscrites dans le désordre exprès
        app.inscrireVoiture(1);
        app.inscrireVoiture(2);

        Resultat r = app.demarrerCourse(new SimulationSequentielle());

        assertEquals(1, r.getGagnant().getVoiture().getId());
        assertEquals(2, r.getClassement().get(1).getVoiture().getId());
        assertEquals(3, r.getClassement().get(2).getVoiture().getId());
        assertEquals(10, r.getNbToursTotal());  // 100 / 10
        for (Participation p : r.getClassement()) {
            assertEquals(100, p.getDistanceParcourue(), 0.001);
        }
    }

    @Test
    void classement_exAequoDepartagesParTempsTheoriquePuisId() {
        // vitesses 25 et 30 sur 100 km : toutes deux arrivent au tour 4
        // temps théoriques 4.0 et 3.33 -> la plus rapide (id 2) passe devant
        Participation lente = new Participation(new Voiture(1, "A", "A", 25));
        Participation rapide = new Participation(new Voiture(2, "B", "B", 30));
        // même vitesse : départage par identifiant
        Participation memeA = new Participation(new Voiture(4, "D", "D", 25));
        List<Participation> liste = new ArrayList<>(List.of(memeA, lente, rapide));
        for (Participation p : liste) {
            for (int i = 0; i < 4; i++) {
                p.avancer(100);
            }
        }

        liste.sort(new ComparateurArrivee(100));

        assertEquals(2, liste.get(0).getVoiture().getId());
        assertEquals(1, liste.get(1).getVoiture().getId());
        assertEquals(4, liste.get(2).getVoiture().getId());
    }
}
