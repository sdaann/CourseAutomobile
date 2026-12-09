package fr.nanterre.course.modele;

/**
 * État d'une course (F2, F3).
 * «enumeration» dans le diagramme de classes.
 */
public enum EtatCourse {
    EN_PREPARATION,   // course créée, on inscrit les voitures
    EN_COURS,         // simulation lancée
    TERMINEE          // toutes les voitures sont arrivées
}
