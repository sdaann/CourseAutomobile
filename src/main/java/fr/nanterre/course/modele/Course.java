package fr.nanterre.course.modele;

import java.util.ArrayList;
import java.util.List;

/**
 * F2 - Une course : id, nom, distance totale et ses participations.
 * Composition Course ◆ Participation : les participations sont créées ICI (new).
 */
public class Course {

    private int id;
    private String nom;
    private double distanceTotale;
    private EtatCourse etat;
    private List<Participation> participations;

    public Course(int id, String nom, double distanceTotale) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant de la course doit être strictement positif.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la course ne peut pas être vide.");
        }
        if (distanceTotale <= 0) {
            throw new IllegalArgumentException("La distance totale doit être strictement positive (reçu : " + distanceTotale + ").");
        }
        this.id = id;
        this.nom = nom;
        this.distanceTotale = distanceTotale;
        this.etat = EtatCourse.EN_PREPARATION;
        this.participations = new ArrayList<>();
    }

    /** F2 : inscrire une voiture (création de sa Participation). */
    public void inscrire(Voiture v) {
        if (etat != EtatCourse.EN_PREPARATION) {
            throw new IllegalStateException("Impossible d'inscrire une voiture : la course a déjà démarré.");
        }
        if (contient(v)) {
            throw new IllegalStateException("La voiture " + v.getNom() + " (id " + v.getId() + ") est déjà inscrite.");
        }
        participations.add(new Participation(v));
    }

    /** Vrai si la voiture est déjà inscrite (on compare les identifiants). */
    public boolean contient(Voiture v) {
        for (Participation p : participations) {
            if (p.getVoiture().getId() == v.getId()) {
                return true;
            }
        }
        return false;
    }

    /** F2/F5 : au moins deux voitures pour démarrer. */
    public void verifierConfiguration() {
        if (participations.size() < 2) {
            throw new IllegalStateException("Il faut au moins 2 voitures pour démarrer la course ("
                    + participations.size() + " inscrite(s)).");
        }
    }

    /** F3 : vrai quand toutes les voitures ont franchi la ligne. */
    public boolean toutesArrivees() {
        for (Participation p : participations) {
            if (!p.estArrivee()) {
                return false;
            }
        }
        return true;
    }

    public boolean estTerminee() { return etat == EtatCourse.TERMINEE; }

    public void setEtat(EtatCourse etat) { this.etat = etat; }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public double getDistanceTotale() { return distanceTotale; }
    public EtatCourse getEtat() { return etat; }
    public List<Participation> getParticipations() { return participations; }

    /** F2 : informations de la course avant démarrage. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Course [").append(id).append("] ").append(nom)
          .append(" - distance : ").append(distanceTotale).append(" km")
          .append(" - état : ").append(etat).append("\n");
        sb.append("Participants (").append(participations.size()).append(") :\n");
        if (participations.isEmpty()) {
            sb.append("  (aucune voiture inscrite)\n");
        }
        for (Participation p : participations) {
            sb.append("  - ").append(p.getVoiture()).append("\n");
        }
        return sb.toString();
    }
}
