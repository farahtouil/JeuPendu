package org.example;

import javax.swing.SwingUtilities;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) {
        String baseDir = System.getProperty("user.dir");
        String cheminMots = baseDir + "/mots.txt";

        if (!Files.exists(Paths.get(cheminMots))) {
            cheminMots = "src/main/java/org/example/mots.txt";
        }

        ChargeurMots chargeur = new ChargeurMots(cheminMots);

        try {
            chargeur.chargerAvecDomaines();
        } catch (Exception e) {
            System.out.println("Erreur chargement mots: " + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> new JeuPenduGUI(chargeur));
    }
}
