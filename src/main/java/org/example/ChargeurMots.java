package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChargeurMots {

    private final String cheminFichier;
    private Map<String, List<String>> motsParDomaine;

    public ChargeurMots(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public Map<String, List<String>> chargerAvecDomaines() throws IOException {
        motsParDomaine = new LinkedHashMap<>();
        String domaineCourant = "DIVERS";

        try (BufferedReader reader = new BufferedReader(new FileReader(cheminFichier))) {
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                ligne = ligne.trim();
                if (ligne.isEmpty()) continue;

                if (ligne.startsWith("#")) {
                    domaineCourant = ligne.substring(1).toUpperCase();
                    motsParDomaine.putIfAbsent(domaineCourant, new ArrayList<>());
                } else {
                    motsParDomaine.computeIfAbsent(domaineCourant, k -> new ArrayList<>()).add(ligne.toUpperCase());
                }
            }
        }

        if (motsParDomaine.isEmpty() || motsParDomaine.values().stream().allMatch(List::isEmpty)) {
            throw new IOException("Aucun mot trouve dans " + cheminFichier);
        }

        return motsParDomaine;
    }

    public List<String> getMotsParDifficulte(String domaine, String difficulte) {
        List<String> mots = motsParDomaine.getOrDefault(domaine, new ArrayList<>());
        List<String> resultat = new ArrayList<>();

        for (String mot : mots) {
            int len = mot.length();
            boolean correspond;
            switch (difficulte.toUpperCase()) {
                case "FACILE":   correspond = len <= 5;  break;
                case "MOYEN":    correspond = len >= 6 && len <= 8; break;
                case "DIFFICILE": correspond = len >= 9;  break;
                default:         correspond = true;
            }
            if (correspond) resultat.add(mot);
        }
        return resultat;
    }

    public List<String> getDomaines() {
        return new ArrayList<>(motsParDomaine.keySet());
    }

    public List<String> getTousLesMots() {
        List<String> tous = new ArrayList<>();
        for (List<String> mots : motsParDomaine.values()) {
            tous.addAll(mots);
        }
        return tous;
    }

    public Map<String, List<String>> getMotsParDomaine() {
        return motsParDomaine;
    }

    public void ajouterMot(String domaine, String mot) {
        motsParDomaine.computeIfAbsent(domaine.toUpperCase(), k -> new ArrayList<>()).add(mot.toUpperCase());
    }

    public void supprimerMot(String mot) {
        mot = mot.toUpperCase();
        for (List<String> mots : motsParDomaine.values()) {
            mots.remove(mot);
        }
    }

    public void sauvegarder() throws IOException {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(cheminFichier))) {
            for (var entry : motsParDomaine.entrySet()) {
                writer.println("#" + entry.getKey());
                for (String mot : entry.getValue()) {
                    writer.println(mot);
                }
                writer.println();
            }
        }
    }
}
