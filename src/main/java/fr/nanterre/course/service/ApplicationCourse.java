package fr.nanterre.course.service;

import fr.nanterre.course.modele.Course;
import fr.nanterre.course.modele.EtatCourse;
import fr.nanterre.course.modele.Resultat;
import fr.nanterre.course.modele.Voiture;
import fr.nanterre.course.simulation.StrategieSimulation;

import java.util.List;

/**
 * Pattern FAÇADE (cours Design Patterns) : point d'entrée unique vers le métier.
 * Le menu (ihm) et les tests JUnit n'appellent QUE cette classe.
 * Aucune lecture clavier ni affichage ici : les erreurs sont signalées par exceptions
 *   - IllegalArgumentException : donnée invalide (vitesse, distance, id...)
 *   - IllegalStateException    : action interdite dans l'état actuel
 */
public class ApplicationCourse {

    private GestionnaireVoitures garage;   // composition ◆ (créé ici)
    private Course courseCourante;         // 0..1 : une seule course à la fois (F2)
    private Resultat dernierResultat;      // 0..1 : pour « Consulter les résultats » (F4)

    public ApplicationCourse() {
        this.garage = new GestionnaireVoitures();
        this.courseCourante = null;
        this.dernierResultat = null;
    }

    // ===================== F1 - Gestion des voitures =====================

    public void ajouterVoiture(int id, String nom, String marque, double vitesse) {
        garage.ajouter(new Voiture(id, nom, marque, vitesse));
    }

    public List<Voiture> listerVoitures() {
        return garage.lister();
    }

    public Voiture rechercherVoiture(int id) {
        return garage.rechercher(id);
    }

    /** Interdit si la voiture est inscrite à une course non terminée. */
    public void modifierVoiture(int id, String nom, String marque, double vitesse) {
        Voiture v = garage.rechercher(id);
        if (estEngagee(v)) {
            throw new IllegalStateException("La voiture " + v.getNom()
                    + " est inscrite à une course non terminée : modification impossible.");
        }
        // on valide TOUT avant de modifier, pour ne pas laisser la voiture à moitié modifiée
        new Voiture(id, nom, marque, vitesse);
        v.setNom(nom);
        v.setMarque(marque);
        v.setVitesse(vitesse);
    }

    /** Interdit si la voiture est inscrite à une course non terminée. */
    public void supprimerVoiture(int id) {
        Voiture v = garage.rechercher(id);
        if (estEngagee(v)) {
            throw new IllegalStateException("La voiture " + v.getNom()
                    + " est inscrite à une course non terminée : suppression impossible.");
        }
        garage.supprimer(id);
    }

    // ===================== F2 - Configuration d'une course =====================

    /** Crée une course : elle REMPLACE la précédente (F2). */
    public void creerCourse(int id, String nom, double distance) {
        if (courseCourante != null && courseCourante.getEtat() == EtatCourse.EN_COURS) {
            throw new IllegalStateException("Une course est en cours : impossible d'en créer une nouvelle.");
        }
        courseCourante = new Course(id, nom, distance);
        dernierResultat = null;   // les résultats de la course remplacée ne sont plus consultables
    }

    public void inscrireVoiture(int idVoiture) {
        if (courseCourante == null) {
            throw new IllegalStateException("Aucune course n'a été créée.");
        }
        courseCourante.inscrire(garage.rechercher(idVoiture));
    }

    public Course getCourseCourante() {
        if (courseCourante == null) {
            throw new IllegalStateException("Aucune course n'a été créée.");
        }
        return courseCourante;
    }

    // ===================== F3 / F4 - Simulation et résultats =====================

    /**
     * Lance la course avec la stratégie choisie (pattern STRATÉGIE) :
     * new SimulationSequentielle(), new SimulationThreads(500) ou new SimulationPool(3, 500).
     */
    public Resultat demarrerCourse(StrategieSimulation strategie) {
        if (courseCourante == null) {
            throw new IllegalStateException("Aucune course n'a été créée.");
        }
        if (courseCourante.getEtat() != EtatCourse.EN_PREPARATION) {
            throw new IllegalStateException("Cette course a déjà été lancée : créez une nouvelle course.");
        }
        courseCourante.verifierConfiguration();          // >= 2 voitures
        courseCourante.setEtat(EtatCourse.EN_COURS);
        dernierResultat = strategie.simuler(courseCourante);
        courseCourante.setEtat(EtatCourse.TERMINEE);
        return dernierResultat;
    }

    public Resultat getDernierResultat() {
        if (dernierResultat == null) {
            throw new IllegalStateException("Aucun résultat disponible : aucune course n'a encore été terminée.");
        }
        return dernierResultat;
    }

    /** Vrai si la voiture est inscrite à une course non terminée. */
    private boolean estEngagee(Voiture v) {
        return courseCourante != null && !courseCourante.estTerminee() && courseCourante.contient(v);
    }
}
