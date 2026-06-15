package org.example;

public abstract class Jeu {

    protected String nomJeu;
    protected boolean enCours;

    public Jeu(String nomJeu) {
        this.nomJeu  = nomJeu;
        this.enCours = false;
    }

    public abstract void jouer();
    public abstract void reinitialiser();

    public String getNomJeu() {
        return nomJeu;
    }

    public boolean isEnCours() {
        return enCours;
    }
}
