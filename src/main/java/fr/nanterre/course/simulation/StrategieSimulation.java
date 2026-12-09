package fr.nanterre.course.simulation;

import fr.nanterre.course.modele.Course;
import fr.nanterre.course.modele.Resultat;

/**
 * Pattern STRATÉGIE (cours Design Patterns) : l'algorithme de simulation est
 * interchangeable. ApplicationCourse ne change pas quand on ajoute un mode (OCP).
 */
public interface StrategieSimulation {
    Resultat simuler(Course course);
}
