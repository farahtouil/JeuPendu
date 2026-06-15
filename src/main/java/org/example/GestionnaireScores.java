package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestionnaireScores implements Affichable {

    // Map : associe chaque joueur à son score
    private final Map<String, Integer> scores;

    public GestionnaireScores() {
        this.scores = new HashMap<>();
    }

    public void ajouterScore(String joueur, int points) {
        // getOrDefault : retourne 0 si le joueur est inconnu
        int scoreActuel = scores.getOrDefault(joueur, 0);
        scores.put(joueur, scoreActuel + points);
    }

    public int getScore(String joueur) {
        return scores.getOrDefault(joueur, 0);
    }

    public List<Map.Entry<String, Integer>> getClassement() {
        List<Map.Entry<String, Integer>> liste =
                new ArrayList<>(scores.entrySet());

        // Tri décroissant par valeur (score)
        liste.sort((a, b) -> b.getValue() - a.getValue());
        return liste;
    }

    @Override
    public void afficher() {
        System.out.println("\n===== CLASSEMENT =====");
        if (scores.isEmpty()) {
            System.out.println("Aucun score enregistré.");
            return;
        }
        int rang = 1;
        for (Map.Entry<String, Integer> entree : getClassement()) {
            System.out.printf("%d. %-15s %d pts%n",
                    rang++, entree.getKey(), entree.getValue());
        }
        System.out.println("=====================");
    }

    public boolean isEmpty() {
        return scores.isEmpty();
    }
}
