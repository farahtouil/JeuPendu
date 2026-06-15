package org.example;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;


public class JeuPendu extends Jeu implements Affichable {

    private static final int MAX_ESSAIS = 7;

    private final List<String>    listeMots;
    private final GestionnaireScores scores;
    private final Scanner           scanner;
    private final Random            random;

    private Mot              motCourant;
    private Set<Character>  lettresEssayees;  // HashSet : pas de doublons
    private int              essaisRestants;
    private String           nomJoueur;

    public JeuPendu(List<String> listeMots, String nomJoueur) {
        super("Jeu du Pendu");   // appel constructeur Jeu
        this.listeMots  = listeMots;
        this.nomJoueur  = nomJoueur;
        this.scores     = new GestionnaireScores();
        this.scanner    = new Scanner(System.in);
        this.random     = new Random();
        reinitialiser();
    }


    @Override
    public void reinitialiser() {
        // Choisir un mot aléatoire dans la liste
        String motAleatoire = listeMots.get(random.nextInt(listeMots.size()));
        motCourant      = new Mot(motAleatoire);
        lettresEssayees = new HashSet<>();
        essaisRestants  = MAX_ESSAIS;
        enCours         = true;
    }

    @Override
    public void jouer() {
        System.out.println("\nBienvenue " + nomJoueur + " dans le " + nomJeu + " !");

        while (enCours) {
            afficher();   // affiche l'état du jeu

            System.out.print("Entrez une lettre : ");
            String saisie = scanner.nextLine().trim().toUpperCase();

            if (saisie.isEmpty() || saisie.length() > 1 || !Character.isLetter(saisie.charAt(0))) {
                System.out.println("Saisie invalide. Entrez une seule lettre.");
                continue;
            }

            char lettre = saisie.charAt(0);

            try {
                deviner(lettre);
            } catch (LettreDejaEssayeeException e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }

        // Fin de partie
        if (motCourant.estDevine(lettresEssayees)) {
            int points = essaisRestants * 10;
            System.out.println("\nBravo ! Mot trouvé : " + motCourant.getValeur());
            System.out.println("Points gagnés : " + points);
            scores.ajouterScore(nomJoueur, points);
        } else {
            System.out.println("\nPerdu ! Le mot était : " + motCourant.getValeur());
        }

        scores.afficher();
        proposerRejouer();
    }


//tente de deviner
    public void deviner(char lettre) throws LettreDejaEssayeeException {
        if (lettresEssayees.contains(lettre)) {
            throw new LettreDejaEssayeeException(lettre);
        }

        lettresEssayees.add(lettre);

        if (motCourant.contientLettre(lettre)) {
            System.out.println("Bonne lettre !");
        } else {
            essaisRestants--;
            System.out.println("Lettre absente. Essais restants : " + essaisRestants);
        }

        // Vérifier fin de partie
        if (motCourant.estDevine(lettresEssayees) || essaisRestants == 0) {
            enCours = false;
        }
    }


    @Override
    public void afficher() {
        System.out.println("\n──────────────────────────");
        dessinerPendu(essaisRestants);
        System.out.println("Mot    : " + motCourant.getMasque(lettresEssayees));
        System.out.println("Essais : " + essaisRestants + "/" + MAX_ESSAIS);
        System.out.println("Lettres essayées : " + lettresEssayees);
        System.out.println("──────────────────────────");
    }


    private void dessinerPendu(int essaisRestants) {
        String[] etapes = {
                "  +---+\n  |   |\n  O   |\n /|\\  |\n / \\  |\n      |\n=========",
                "  +---+\n  |   |\n  O   |\n /|\\  |\n /    |\n      |\n=========",
                "  +---+\n  |   |\n  O   |\n /|\\  |\n      |\n      |\n=========",
                "  +---+\n  |   |\n  O   |\n /|   |\n      |\n      |\n=========",
                "  +---+\n  |   |\n  O   |\n  |   |\n      |\n      |\n=========",
                "  +---+\n  |   |\n  O   |\n      |\n      |\n      |\n=========",
                "  +---+\n  |   |\n      |\n      |\n      |\n      |\n=========",
                "  +---+\n      |\n      |\n      |\n      |\n      |\n========="
        };
        int index = Math.min(MAX_ESSAIS - essaisRestants, etapes.length - 1);
        System.out.println(etapes[index]);
    }


    private void proposerRejouer() {
        System.out.print("\nRejouer ? (o/n) : ");
        String rep = scanner.nextLine().trim().toLowerCase();
        if (rep.equals("o")) {
            reinitialiser();
            jouer();
        } else {
            System.out.println("Merci d'avoir joué. Au revoir !");
        }
    }
}
