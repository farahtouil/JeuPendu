package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Joueur extends EntiteJeu implements AffichableStats {

    private static final String FICHIER = System.getProperty("user.dir") + "/scores.txt";

    private String username;
    private int scoreTotal;
    private int partiesJouees;

    public Joueur(String username) {
        super(username);
        this.username = username;
        this.scoreTotal = 0;
        this.partiesJouees = 0;
    }

    public Joueur(String username, int scoreTotal, int partiesJouees) {
        super(username);
        this.username = username;
        this.scoreTotal = scoreTotal;
        this.partiesJouees = partiesJouees;
    }

    public void ajouterPartie(int points) {
        this.scoreTotal += points;
        this.partiesJouees++;
    }

    public int getClassement(List<Joueur> tous) {
        tous.sort((a, b) -> b.scoreTotal - a.scoreTotal);
        for (int i = 0; i < tous.size(); i++) {
            if (tous.get(i).username.equals(this.username)) {
                return i + 1;
            }
        }
        return -1;
    }


    public static List<Joueur> chargerTous() {
        List<Joueur> liste = new ArrayList<>();
        try {
            Path path = Paths.get(FICHIER);
            if (Files.exists(path)) {
                for (String ligne : Files.readAllLines(path)) {
                    String[] parts = ligne.split(":");
                    if (parts.length == 3) {
                        liste.add(new Joueur(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Impossible de charger les scores.");
        }
        return liste;
    }

    public static void sauvegarderTous(List<Joueur> joueurs) {
        try {
            Path path = Paths.get(FICHIER);
            Files.createDirectories(path.getParent());
            List<String> lignes = joueurs.stream()
                    .map(j -> j.username + ":" + j.scoreTotal + ":" + j.partiesJouees)
                    .collect(Collectors.toList());
            Files.write(path, lignes);
        } catch (IOException e) {
            System.out.println("Impossible de sauvegarder les scores.");
        }
    }

    public static Joueur trouverOuCreer(String username, List<Joueur> tous) {
        for (Joueur j : tous) {
            if (j.username.equalsIgnoreCase(username)) {
                return j;
            }
        }
        Joueur nouveau = new Joueur(username);
        tous.add(nouveau);
        return nouveau;
    }

    @Override
    public String getIdentifiant() {
        return username;
    }


    @Override
    public String getLigneStats() {
        return username + " | Score: " + scoreTotal + " | Parties: " + partiesJouees;
    }


    public String getUsername() { return username; }
    public int getScoreTotal() { return scoreTotal; }
    public int getPartiesJouees() { return partiesJouees; }
}
