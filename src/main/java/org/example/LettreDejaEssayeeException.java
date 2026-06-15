package org.example;

public class LettreDejaEssayeeException extends Exception {

    private final char lettre;

    public LettreDejaEssayeeException(char lettre) {
        super("La lettre '" + lettre + "' a déjà été essayée !");
        this.lettre = lettre;
    }

    public char getLettre() {
        return lettre;
    }
}
