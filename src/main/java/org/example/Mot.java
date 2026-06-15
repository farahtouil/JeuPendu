package org.example;

public class Mot {

    private final String valeur;

    public Mot(String valeur) {
        this.valeur = valeur.toUpperCase();
    }

    public String getMasque(java.util.Set<Character> trouvees) {
        StringBuilder masque = new StringBuilder();

        for (char c : valeur.toCharArray()) {
            if (trouvees.contains(c)) {
                masque.append(c);
            } else {
                masque.append('_');
            }
            masque.append(' ');
        }

        return masque.toString().trim();
    }

    public boolean estDevine(java.util.Set<Character> trouvees) {
        for (char c : valeur.toCharArray()) {
            if (!trouvees.contains(c)) return false;
        }
        return true;
    }

    public boolean contientLettre(char lettre) {
        return valeur.indexOf(Character.toUpperCase(lettre)) != -1;
    }

    // Getter
    public String getValeur() { return valeur; }
}
