package org.example;

public abstract class EntiteJeu {

    protected String nom;

    public EntiteJeu(String nom) {
        this.nom = nom;
    }

    public abstract String getIdentifiant();

    public String getNom() {
        return nom;
    }
}
