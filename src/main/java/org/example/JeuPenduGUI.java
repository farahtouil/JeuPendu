package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

public class JeuPenduGUI extends JFrame {

    private static final int MAX_ESSAIS = 7;

    private final ChargeurMots chargeur;
    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    private Joueur joueurCourant;
    private List<Joueur> tousLesJoueurs;
    private List<String> motsDuMatch;
    private int motIndex;
    private int scoreMatch;
    private int essaisRestants;
    private int derniereScoreMot;
    private Mot motCourant;
    private Set<Character> lettresEssayees;
    private String difficulteCourante;
    private String domaineCourant;

    public JeuPenduGUI(ChargeurMots chargeur) {
        super("Jeu du Pendu");
        this.chargeur = chargeur;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 720);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        add(mainPanel);

        tousLesJoueurs = Joueur.chargerTous();

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                Joueur.sauvegarderTous(tousLesJoueurs);
            }
        });

        mainPanel.add(new WelcomePanel(), "welcome");
        cardLayout.show(mainPanel, "welcome");
        setVisible(true);
    }

    private void navigate(String panel) {
        cardLayout.show(mainPanel, panel);
    }

    private JButton boutonMenu(String texte, Color bg, Runnable action) {
        JButton btn = new JButton(texte);
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(250, 50));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel cadreSombre() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(30, 30, 30));
        return p;
    }

    // ================================================================
    // WELCOME PANEL
    // ================================================================

    private class WelcomePanel extends JPanel {
        WelcomePanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 10, 8, 10);

            JLabel title = new JLabel("JEU DU PENDU");
            title.setFont(new Font("Arial", Font.BOLD, 38));
            title.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            add(title, gbc);

            JLabel sub = new JLabel("Entrez votre nom d'utilisateur");
            sub.setFont(new Font("Arial", Font.PLAIN, 14));
            sub.setForeground(Color.LIGHT_GRAY);
            gbc.gridy = 1;
            add(sub, gbc);

            JTextField nameField = new JTextField(15);
            nameField.setFont(new Font("Arial", Font.PLAIN, 18));
            nameField.setHorizontalAlignment(JTextField.CENTER);
            gbc.gridy = 2;
            gbc.insets = new Insets(15, 10, 20, 10);
            add(nameField, gbc);

            JButton startBtn = new JButton("Continuer");
            startBtn.setFont(new Font("Arial", Font.BOLD, 18));
            startBtn.setBackground(new Color(50, 150, 50));
            startBtn.setForeground(Color.WHITE);
            startBtn.setFocusPainted(false);
            startBtn.setPreferredSize(new Dimension(180, 45));
            startBtn.addActionListener(e -> {
                String nom = nameField.getText().trim();
                if (nom.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Veuillez entrer un nom.");
                    return;
                }
                joueurCourant = Joueur.trouverOuCreer(nom, tousLesJoueurs);
                if (joueurCourant.getUsername().equalsIgnoreCase("admin")) {
                    mainPanel.add(new AdminPanel(), "admin");
                    navigate("admin");
                } else {
                    mainPanel.add(new MainMenuPanel(), "menu");
                    navigate("menu");
                }
            });
            gbc.gridy = 3;
            gbc.insets = new Insets(5, 10, 5, 10);
            add(startBtn, gbc);

            nameField.addActionListener(e -> startBtn.doClick());
        }
    }

    // ================================================================
    // MAIN MENU PANEL
    // ================================================================

    private class MainMenuPanel extends JPanel {
        MainMenuPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);

            JLabel title = new JLabel("Menu Principal");
            title.setFont(new Font("Arial", Font.BOLD, 28));
            title.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            add(title, gbc);

            JLabel userLabel = new JLabel("Connecte : " + joueurCourant.getUsername());
            userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            userLabel.setForeground(Color.LIGHT_GRAY);
            gbc.gridy = 1;
            add(userLabel, gbc);

            gbc.gridy = 2;
            gbc.insets = new Insets(20, 10, 5, 10);
            add(boutonMenu("Nouvelle Partie", new Color(50, 150, 50), () -> {
                mainPanel.add(new DifficultyPanel(), "difficulte");
                navigate("difficulte");
            }), gbc);

            gbc.gridy = 3;
            gbc.insets = new Insets(5, 10, 5, 10);
            add(boutonMenu("Classement", new Color(60, 80, 180), () -> {
                mainPanel.add(new LeaderboardPanel(), "classement");
                navigate("classement");
            }), gbc);

            gbc.gridy = 4;
            add(boutonMenu("Mes Statistiques", new Color(180, 120, 40), () -> {
                mainPanel.add(new StatsPanel(), "stats");
                navigate("stats");
            }), gbc);

            gbc.gridy = 5;
            gbc.insets = new Insets(30, 10, 5, 10);
            add(boutonMenu("Deconnexion", new Color(150, 50, 50), () -> {
                joueurCourant = null;
                navigate("welcome");
            }), gbc);
        }
    }

    // ================================================================
    // DIFFICULTY PANEL
    // ================================================================

    private class DifficultyPanel extends JPanel {
        DifficultyPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 10, 15, 10);

            JLabel title = new JLabel("Choisissez la difficulte");
            title.setFont(new Font("Arial", Font.BOLD, 24));
            title.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            add(title, gbc);

            String[][] niveaux = {
                {"Facile", "(≤ 5 lettres)", "80, 180, 80"},
                {"Moyen", "(6 - 8 lettres)", "180, 160, 60"},
                {"Difficile", "(≥ 9 lettres)", "180, 80, 80"}
            };

            for (int i = 0; i < niveaux.length; i++) {
                gbc.gridy = i + 1;
                JButton btn = new JButton("<html><center>" + niveaux[i][0] + "<br><small>" + niveaux[i][1] + "</small></center></html>");
                btn.setFont(new Font("Arial", Font.BOLD, 18));
                btn.setForeground(Color.WHITE);
                btn.setFocusPainted(false);
                btn.setPreferredSize(new Dimension(250, 70));
                String[] rgb = niveaux[i][2].split(", ");
                btn.setBackground(new Color(Integer.parseInt(rgb[0]), Integer.parseInt(rgb[1]), Integer.parseInt(rgb[2])));
                String diff = niveaux[i][0];
                btn.addActionListener(e -> {
                    difficulteCourante = diff.toUpperCase();
                    mainPanel.add(new DomainPanel(), "domaine");
                    navigate("domaine");
                });
                add(btn, gbc);
            }

            gbc.gridy = 5;
            gbc.insets = new Insets(20, 10, 5, 10);
            add(boutonMenu("Retour", new Color(100, 100, 100), () -> navigate("menu")), gbc);
        }
    }

    // ================================================================
    // DOMAIN PANEL
    // ================================================================

    private class DomainPanel extends JPanel {
        DomainPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);

            JLabel title = new JLabel("Choisissez un domaine");
            title.setFont(new Font("Arial", Font.BOLD, 24));
            title.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            add(title, gbc);

            List<String> domaines = chargeur.getDomaines();
            for (int i = 0; i < domaines.size(); i++) {
                gbc.gridy = i + 1;
                String d = domaines.get(i);
                JButton btn = new JButton(d);
                btn.setFont(new Font("Arial", Font.BOLD, 18));
                btn.setBackground(new Color(70, 70, 70));
                btn.setForeground(Color.WHITE);
                btn.setFocusPainted(false);
                btn.setPreferredSize(new Dimension(250, 50));
                btn.addActionListener(e -> {
                    domaineCourant = d;
                    preparerMatch();
                    mainPanel.add(new GamePanel(), "jeu");
                    navigate("jeu");
                });
                add(btn, gbc);
            }

            gbc.gridy = domaines.size() + 1;
            gbc.insets = new Insets(20, 10, 5, 10);
            add(boutonMenu("Retour", new Color(100, 100, 100), () -> navigate("difficulte")), gbc);
        }
    }

    // ================================================================
    // GAME PANEL
    // ================================================================

    private void preparerMatch() {
        List<String> mots = chargeur.getMotsParDifficulte(domaineCourant, difficulteCourante);
        Collections.shuffle(mots);
        motsDuMatch = mots.subList(0, Math.min(4, mots.size()));
        motIndex = 0;
        scoreMatch = 0;
        chargerMotSuivant();
    }

    private void chargerMotSuivant() {
        if (motIndex >= motsDuMatch.size()) {
            mainPanel.add(new EndMatchPanel(), "fin");
            navigate("fin");
            return;
        }
        motCourant = new Mot(motsDuMatch.get(motIndex));
        lettresEssayees = new HashSet<>();
        essaisRestants = MAX_ESSAIS;
    }

    private class GamePanel extends JPanel {
        private final JLabel wordLabel;
        private final JLabel statusLabel;
        private final JLabel progressLabel;
        private final JLabel lettersLabel;
        private final JButton[] letterButtons;
        private final HangmanCanvas hangmanCanvas;
        private boolean motTermine = false;

        GamePanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(40, 40, 40));

            hangmanCanvas = new HangmanCanvas();
            hangmanCanvas.setPreferredSize(new Dimension(500, 200));
            hangmanCanvas.setBackground(new Color(40, 40, 40));

            JPanel centerPanel = new JPanel(new GridBagLayout());
            centerPanel.setBackground(new Color(40, 40, 40));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(3, 5, 3, 5);
            gbc.gridx = 0;

            progressLabel = new JLabel("", SwingConstants.CENTER);
            progressLabel.setFont(new Font("Arial", Font.BOLD, 16));
            progressLabel.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            centerPanel.add(progressLabel, gbc);

            wordLabel = new JLabel("", SwingConstants.CENTER);
            wordLabel.setFont(new Font("Monospaced", Font.BOLD, 30));
            wordLabel.setForeground(Color.WHITE);
            gbc.gridy = 1;
            centerPanel.add(wordLabel, gbc);

            statusLabel = new JLabel("", SwingConstants.CENTER);
            statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            statusLabel.setForeground(new Color(255, 200, 100));
            gbc.gridy = 2;
            centerPanel.add(statusLabel, gbc);

            lettersLabel = new JLabel("", SwingConstants.CENTER);
            lettersLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            lettersLabel.setForeground(new Color(180, 180, 180));
            gbc.gridy = 3;
            centerPanel.add(lettersLabel, gbc);

            JPanel lettersPanel = new JPanel(new GridLayout(4, 7, 3, 3));
            lettersPanel.setBackground(new Color(40, 40, 40));
            letterButtons = new JButton[26];
            for (int i = 0; i < 26; i++) {
                char c = (char) ('A' + i);
                JButton btn = new JButton(String.valueOf(c));
                btn.setFont(new Font("Arial", Font.BOLD, 13));
                btn.setPreferredSize(new Dimension(42, 38));
                btn.setBackground(new Color(70, 70, 70));
                btn.setForeground(Color.WHITE);
                btn.setFocusPainted(false);
                char fc = c;
                btn.addActionListener(e -> deviner(btn, fc));
                letterButtons[i] = btn;
                lettersPanel.add(btn);
            }

            add(hangmanCanvas, BorderLayout.NORTH);
            add(centerPanel, BorderLayout.CENTER);
            add(lettersPanel, BorderLayout.SOUTH);

            mettreAJour();
        }

        void mettreAJour() {
            progressLabel.setText("Mot " + (motIndex + 1) + "/" + motsDuMatch.size() + "  |  Score: " + (int) scoreMatch);
            wordLabel.setText(motCourant.getMasque(lettresEssayees));
            statusLabel.setText("Essais: " + essaisRestants + "/" + MAX_ESSAIS);
            lettersLabel.setText("Essayees: " + (lettresEssayees.isEmpty() ? "-" : lettresEssayees));
            repaint();
        }

        void afficherMessage(String msg) {
            statusLabel.setText(msg + "  |  Essais: " + essaisRestants + "/" + MAX_ESSAIS);
        }

        void deviner(JButton btn, char lettre) {
            if (motTermine) return;
            btn.setEnabled(false);

            if (lettresEssayees.contains(lettre)) {
                btn.setBackground(new Color(180, 180, 50));
                afficherMessage("Deja essayee !");
                return;
            }

            lettresEssayees.add(lettre);

            if (motCourant.contientLettre(lettre)) {
                btn.setBackground(new Color(50, 150, 50));
                afficherMessage("Bonne lettre !");
            } else {
                essaisRestants--;
                btn.setBackground(new Color(180, 50, 50));
                afficherMessage("Lettre absente !");
            }

            mettreAJour();

            if (motCourant.estDevine(lettresEssayees)) {
                motTermine = true;
                derniereScoreMot = (int) Math.round(25.0 * essaisRestants / MAX_ESSAIS);
                scoreMatch += derniereScoreMot;
                finDeMot(true);
            } else if (essaisRestants == 0) {
                motTermine = true;
                derniereScoreMot = 0;
                scoreMatch += 0;
                finDeMot(false);
            }
        }

        void finDeMot(boolean gagne) {
            for (JButton btn : letterButtons) btn.setEnabled(false);

            String msg = gagne ? "Mot trouve ! +" + derniereScoreMot + " pts" : "Perdu ! Le mot etait: " + motCourant.getValeur();
            JOptionPane.showMessageDialog(this, msg);

            motIndex++;
            if (motIndex >= motsDuMatch.size()) {
                mainPanel.add(new EndMatchPanel(), "fin");
                navigate("fin");
            } else {
                chargerMotSuivant();
                motTermine = false;
                GamePanel fresh = new GamePanel();
                mainPanel.add(fresh, "jeu");
                navigate("jeu");
            }
        }
    }

    // ================================================================
    // HANGMAN CANVAS
    // ================================================================

    private class HangmanCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setStroke(new BasicStroke(3));
            g2.setColor(new Color(200, 200, 200));
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int bx = w / 2 - 60, by = h - 30;
            int errors = MAX_ESSAIS - (essaisRestants != 0 ? essaisRestants : 0);

            g2.drawLine(bx, by, bx + 120, by);
            g2.drawLine(bx + 20, by, bx + 20, by - 160);
            g2.drawLine(bx + 20, by - 160, bx + 80, by - 160);
            g2.drawLine(bx + 80, by - 160, bx + 80, by - 130);

            if (errors >= 1) {
                g2.setColor(Color.WHITE);
                g2.fillOval(bx + 70, by - 130, 20, 20);
                g2.setColor(new Color(200, 200, 200));
                g2.drawOval(bx + 70, by - 130, 20, 20);
            }
            if (errors >= 2) g2.drawLine(bx + 80, by - 110, bx + 80, by - 50);
            if (errors >= 3) g2.drawLine(bx + 80, by - 100, bx + 50, by - 70);
            if (errors >= 4) g2.drawLine(bx + 80, by - 100, bx + 110, by - 70);
            if (errors >= 5) g2.drawLine(bx + 80, by - 50, bx + 50, by - 20);
            if (errors >= 6) g2.drawLine(bx + 80, by - 50, bx + 110, by - 20);
            if (errors >= 7) {
                g2.setColor(new Color(255, 100, 100));
                g2.drawLine(bx + 70, by - 128, bx + 90, by - 112);
                g2.drawLine(bx + 90, by - 128, bx + 70, by - 112);
            }
        }
    }

    // ================================================================
    // END MATCH PANEL
    // ================================================================

    private class EndMatchPanel extends JPanel {
        EndMatchPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);

            JLabel title = new JLabel("Partie Terminee !");
            title.setFont(new Font("Arial", Font.BOLD, 30));
            title.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            add(title, gbc);

            JLabel scoreLabel = new JLabel("Score: " + (int) scoreMatch + " / 100");
            scoreLabel.setFont(new Font("Arial", Font.BOLD, 24));
            scoreLabel.setForeground(scoreMatch >= 50 ? new Color(50, 200, 50) : new Color(200, 50, 50));
            gbc.gridy = 1;
            add(scoreLabel, gbc);

            JPanel recap = new JPanel();
            recap.setBackground(new Color(50, 50, 50));
            recap.setLayout(new BoxLayout(recap, BoxLayout.Y_AXIS));
            recap.setBorder(new EmptyBorder(10, 20, 10, 20));
            for (int i = 0; i < motsDuMatch.size(); i++) {
                String m = motsDuMatch.get(i);
                JLabel l = new JLabel((i + 1) + ". " + m);
                l.setFont(new Font("Monospaced", Font.PLAIN, 14));
                l.setForeground(Color.WHITE);
                recap.add(l);
            }
            gbc.gridy = 2;
            gbc.insets = new Insets(20, 10, 10, 10);
            add(recap, gbc);

            joueurCourant.ajouterPartie(scoreMatch);
            Joueur.sauvegarderTous(tousLesJoueurs);

            gbc.gridy = 3;
            gbc.insets = new Insets(5, 10, 5, 10);
            add(boutonMenu("Rejouer", new Color(50, 150, 50), () -> {
                mainPanel.add(new DifficultyPanel(), "difficulte");
                navigate("difficulte");
            }), gbc);

            gbc.gridy = 4;
            add(boutonMenu("Menu Principal", new Color(60, 80, 180), () -> {
                mainPanel.add(new MainMenuPanel(), "menu");
                navigate("menu");
            }), gbc);
        }
    }

    // ================================================================
    // LEADERBOARD PANEL
    // ================================================================

    private class LeaderboardPanel extends JPanel {
        LeaderboardPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 10, 8, 10);

            JLabel title = new JLabel("Classement");
            title.setFont(new Font("Arial", Font.BOLD, 28));
            title.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            add(title, gbc);

            JPanel listPanel = new JPanel();
            listPanel.setBackground(new Color(45, 45, 45));
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            listPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

            List<Joueur> classement = new ArrayList<>();
            for (Joueur j : tousLesJoueurs) {
                if (!j.getUsername().equalsIgnoreCase("admin")) classement.add(j);
            }
            classement.sort((a, b) -> b.getScoreTotal() - a.getScoreTotal());

            if (classement.isEmpty()) {
                JLabel empty = new JLabel("Aucun score enregistre.");
                empty.setFont(new Font("Arial", Font.PLAIN, 14));
                empty.setForeground(Color.LIGHT_GRAY);
                listPanel.add(empty);
            } else {
                JLabel header = new JLabel("Rang  Joueur                  Score    Parties");
                header.setFont(new Font("Monospaced", Font.BOLD, 13));
                header.setForeground(new Color(255, 215, 0));
                listPanel.add(header);
                listPanel.add(Box.createVerticalStrut(5));

                Joueur[] tableau = classement.toArray(new Joueur[0]);
                for (int i = 0; i < tableau.length; i++) {
                    Joueur j = tableau[i];
                    String line = String.format("%-4d %-24s %-8d %d", i + 1, j.getUsername(), j.getScoreTotal(), j.getPartiesJouees());
                    JLabel l = new JLabel(line);
                    l.setFont(new Font("Monospaced", Font.PLAIN, 13));
                    l.setForeground(j.getUsername().equalsIgnoreCase(joueurCourant.getUsername()) ? new Color(255, 215, 0) : Color.WHITE);
                    listPanel.add(l);
                }
            }

            JScrollPane scroll = new JScrollPane(listPanel);
            scroll.setPreferredSize(new Dimension(400, 350));
            scroll.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));
            scroll.getViewport().setBackground(new Color(45, 45, 45));
            gbc.gridy = 1;
            gbc.insets = new Insets(15, 10, 10, 10);
            add(scroll, gbc);

            gbc.gridy = 2;
            add(boutonMenu("Retour", new Color(100, 100, 100), () -> navigate("menu")), gbc);
        }
    }

    // ================================================================
    // STATS PANEL
    // ================================================================

    private class StatsPanel extends JPanel {
        StatsPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(30, 30, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);

            JLabel title = new JLabel("Mes Statistiques");
            title.setFont(new Font("Arial", Font.BOLD, 28));
            title.setForeground(new Color(255, 215, 0));
            gbc.gridy = 0;
            add(title, gbc);

            EntiteJeu entite = joueurCourant;
            AffichableStats affichable = joueurCourant;
            String identifiant = entite.getIdentifiant();
            String ligneStats = affichable.getLigneStats();

            List<Joueur> copie = new ArrayList<>();
            for (Joueur j : tousLesJoueurs) {
                if (!j.getUsername().equalsIgnoreCase("admin")) copie.add(j);
            }
            int classement = joueurCourant.getClassement(copie);

            JPanel info = new JPanel(new GridLayout(4, 1, 5, 10));
            info.setBackground(new Color(50, 50, 50));
            info.setBorder(new EmptyBorder(20, 30, 20, 30));
            info.setPreferredSize(new Dimension(350, 180));

            String[] lignes = {
                "Joueur: " + identifiant,
                "Score total: " + joueurCourant.getScoreTotal(),
                "Parties jouees: " + joueurCourant.getPartiesJouees(),
                "Classement: " + classement + " / " + copie.size()
            };

            for (String ligne : lignes) {
                JLabel l = new JLabel(ligne);
                l.setFont(new Font("Monospaced", Font.BOLD, 16));
                l.setForeground(Color.WHITE);
                info.add(l);
            }
            info.setToolTipText(ligneStats);

            gbc.gridy = 1;
            add(info, gbc);

            gbc.gridy = 2;
            gbc.insets = new Insets(20, 10, 5, 10);
            add(boutonMenu("Retour", new Color(100, 100, 100), () -> navigate("menu")), gbc);
        }
    }

    // ================================================================
    // ADMIN PANEL
    // ================================================================

    private class AdminPanel extends JPanel {
        private final DefaultListModel<String> listModel;
        private final JList<String> wordList;
        private final JComboBox<String> domainCombo;
        private final JTextField wordField;

        AdminPanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(30, 30, 30));

            JLabel title = new JLabel("Administration des Mots", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 24));
            title.setForeground(new Color(255, 215, 0));
            title.setBorder(new EmptyBorder(15, 10, 10, 10));

            listModel = new DefaultListModel<>();
            wordList = new JList<>(listModel);
            wordList.setFont(new Font("Monospaced", Font.PLAIN, 14));
            wordList.setBackground(new Color(50, 50, 50));
            wordList.setForeground(Color.WHITE);
            wordList.setSelectionBackground(new Color(80, 80, 80));

            JScrollPane scroll = new JScrollPane(wordList);
            scroll.setPreferredSize(new Dimension(400, 300));
            scroll.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(new Color(70, 70, 70)),
                    "Mots par domaine", 0, 0, new Font("Arial", Font.BOLD, 12), Color.LIGHT_GRAY));

            JPanel inputPanel = new JPanel(new GridBagLayout());
            inputPanel.setBackground(new Color(40, 40, 40));
            inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);

            JLabel domainLabel = new JLabel("Domaine:");
            domainLabel.setForeground(Color.WHITE);
            gbc.gridx = 0; gbc.gridy = 0;
            inputPanel.add(domainLabel, gbc);

            domainCombo = new JComboBox<>();
            for (String d : chargeur.getDomaines()) {
                domainCombo.addItem(d);
            }
            domainCombo.setPreferredSize(new Dimension(150, 30));
            gbc.gridx = 1;
            inputPanel.add(domainCombo, gbc);

            JLabel wordLabel = new JLabel("Mot:");
            wordLabel.setForeground(Color.WHITE);
            gbc.gridx = 0; gbc.gridy = 1;
            inputPanel.add(wordLabel, gbc);

            wordField = new JTextField(15);
            wordField.setFont(new Font("Arial", Font.PLAIN, 14));
            gbc.gridx = 1;
            inputPanel.add(wordField, gbc);

            JButton addBtn = new JButton("Ajouter");
            addBtn.setBackground(new Color(50, 150, 50));
            addBtn.setForeground(Color.WHITE);
            addBtn.setFocusPainted(false);
            addBtn.addActionListener(e -> ajouterMot());
            gbc.gridx = 0; gbc.gridy = 2;
            inputPanel.add(addBtn, gbc);

            JButton delBtn = new JButton("Supprimer");
            delBtn.setBackground(new Color(180, 50, 50));
            delBtn.setForeground(Color.WHITE);
            delBtn.setFocusPainted(false);
            delBtn.addActionListener(e -> supprimerMot());
            gbc.gridx = 1;
            inputPanel.add(delBtn, gbc);

            JButton logoutBtn = new JButton("Deconnexion");
            logoutBtn.setBackground(new Color(150, 50, 50));
            logoutBtn.setForeground(Color.WHITE);
            logoutBtn.setFocusPainted(false);
            logoutBtn.addActionListener(e -> {
                Joueur.sauvegarderTous(tousLesJoueurs);
                joueurCourant = null;
                navigate("welcome");
            });
            gbc.gridx = 2;
            inputPanel.add(logoutBtn, gbc);

            JPanel bottomPanel = new JPanel();
            bottomPanel.setBackground(new Color(30, 30, 30));

            add(title, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);
            add(inputPanel, BorderLayout.SOUTH);

            rafraichirListe();
        }

        void rafraichirListe() {
            listModel.clear();
            for (var entry : chargeur.getMotsParDomaine().entrySet()) {
                listModel.addElement("--- " + entry.getKey() + " ---");
                for (String mot : entry.getValue()) {
                    listModel.addElement("  " + mot);
                }
            }
        }

        void ajouterMot() {
            String domaine = (String) domainCombo.getSelectedItem();
            String mot = wordField.getText().trim().toUpperCase();
            if (mot.isEmpty() || mot.length() < 2) {
                JOptionPane.showMessageDialog(this, "Mot invalide.");
                return;
            }
            chargeur.ajouterMot(domaine, mot);
            try { chargeur.sauvegarder(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur sauvegarde."); }
            wordField.setText("");
            rafraichirListe();
        }

        void supprimerMot() {
            String selection = wordList.getSelectedValue();
            if (selection == null || selection.startsWith("---")) {
                JOptionPane.showMessageDialog(this, "Selectionnez un mot.");
                return;
            }
            String mot = selection.trim();
            int confirm = JOptionPane.showConfirmDialog(this, "Supprimer '" + mot + "' ?", "Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                chargeur.supprimerMot(mot);
                try { chargeur.sauvegarder(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur sauvegarde."); }
                rafraichirListe();
            }
        }
    }
}
