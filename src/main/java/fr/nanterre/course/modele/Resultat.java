package fr.nanterre.course.modele;

import java.util.List;

/**
 * F4 - Résultat d'une course : classement ordonné + nombre total de tours.
 */
public class Resultat {

    private Course course;
    private List<Participation> classement;   // {ordered} : 1er = gagnant
    private int nbToursTotal;

    public Resultat(Course course, List<Participation> classement, int nbToursTotal) {
        this.course = course;
        this.classement = classement;
        this.nbToursTotal = nbToursTotal;
    }

    /** F4 : le gagnant est le premier du classement. */
    public Participation getGagnant() {
        if (classement.isEmpty()) {
            return null;
        }
        return classement.get(0);
    }

    public List<Participation> getClassement() { return classement; }
    public int getNbToursTotal() { return nbToursTotal; }
    public Course getCourse() { return course; }

    /**
     * F4 : rang, nom, distance finale et nombre de tours de chaque voiture,
     * le gagnant et le nombre total de tours de la simulation.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== RÉSULTATS : ").append(course.getNom())
          .append(" (").append(course.getDistanceTotale()).append(" km) ==========\n");
        int rang = 1;
        for (Participation p : classement) {
            sb.append(String.format("%2d. %-12s distance finale : %7.1f km   tours : %d%n",
                    rang, p.getVoiture().getNom(), p.getDistanceParcourue(), p.getNbTours()));
            rang++;
        }
        Participation gagnant = getGagnant();
        if (gagnant != null) {
            sb.append("Gagnant : ").append(gagnant.getVoiture().getNom())
              .append(" (id ").append(gagnant.getVoiture().getId()).append(")\n");
        }
        sb.append("Nombre total de tours de la simulation : ").append(nbToursTotal).append("\n");
        return sb.toString();
    }
}
