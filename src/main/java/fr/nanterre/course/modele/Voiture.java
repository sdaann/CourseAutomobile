package fr.nanterre.course.modele;

/**
 * F1 - Une voiture et ses caractéristiques STABLES.
 * La distance parcourue n'est PAS ici : elle est dans Participation
 * (une voiture garde ses caractéristiques d'une course à l'autre).
 */
public class Voiture {

    private int id;
    private String nom;
    private String marque;
    private double vitesse;   // distance parcourue par tour (partie 1) / par déplacement (partie 2)

    public Voiture(int id, String nom, String marque, double vitesse) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant doit être un entier strictement positif.");
        }
        this.id = id;
        setNom(nom);
        setMarque(marque);
        setVitesse(vitesse);      // on réutilise les contrôles des setters (F5)
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getMarque() { return marque; }
    public double getVitesse() { return vitesse; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la voiture ne peut pas être vide.");
        }
        this.nom = nom;
    }

    public void setMarque(String marque) {
        if (marque == null || marque.isBlank()) {
            throw new IllegalArgumentException("La marque de la voiture ne peut pas être vide.");
        }
        this.marque = marque;
    }

    /** F5 : refuser une vitesse inférieure ou égale à zéro. */
    public void setVitesse(double vitesse) {
        if (vitesse <= 0) {
            throw new IllegalArgumentException("La vitesse doit être strictement positive (reçu : " + vitesse + ").");
        }
        this.vitesse = vitesse;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + nom + " (" + marque + ") - vitesse : " + vitesse + " km/tour";
    }
}
