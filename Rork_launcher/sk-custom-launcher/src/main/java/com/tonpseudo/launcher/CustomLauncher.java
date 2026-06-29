package com.tonpseudo.launcher; // /!\ À changer avec ton vrai package !

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.prefs.Preferences;

public class CustomLauncher {

    private static final Preferences prefs = Preferences.userNodeForPackage(CustomLauncher.class);

    public static void main(String[] args) {
        JFrame fenetre = new JFrame("Mon Custom Launcher - Spiral Knights");
        fenetre.setSize(450, 400); 
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLocationRelativeTo(null);
        
        JPanel panneau = new JPanel();
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS)); 
        panneau.setBackground(new Color(30, 30, 40)); 
        
        panneau.add(Box.createRigidArea(new Dimension(0, 30))); 
        JLabel titre = new JLabel("Lancement Sécurisé");
        titre.setForeground(Color.WHITE);
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        panneau.add(titre);
        
        panneau.add(Box.createRigidArea(new Dimension(0, 30)));
        
        String ramSauvegardee = prefs.get("ram_choisie", "2 Go");
        String plateformeSauvegardee = prefs.get("plateforme_choisie", "Officiel (Standalone)");

        JPanel ramPanel = new JPanel();
        ramPanel.setBackground(new Color(30, 30, 40));
        ramPanel.setMaximumSize(new Dimension(300, 40));
        JLabel ramLabel = new JLabel("Mémoire (RAM) : ");
        ramLabel.setForeground(Color.WHITE);
        
        String[] optionsRam = {"1 Go", "2 Go", "3 Go", "4 Go", "8 Go"};
        JComboBox<String> listeRam = new JComboBox<>(optionsRam);
        listeRam.setSelectedItem(ramSauvegardee); 
        
        ramPanel.add(ramLabel);
        ramPanel.add(listeRam);
        panneau.add(ramPanel);
        
        JPanel plateformePanel = new JPanel();
        plateformePanel.setBackground(new Color(30, 30, 40));
        plateformePanel.setMaximumSize(new Dimension(300, 40));
        JLabel plateformeLabel = new JLabel("Plateforme : ");
        plateformeLabel.setForeground(Color.WHITE);
        
        String[] optionsPlateforme = {"Officiel (Standalone)", "Steam"};
        JComboBox<String> listePlateforme = new JComboBox<>(optionsPlateforme);
        listePlateforme.setSelectedItem(plateformeSauvegardee); 
        
        plateformePanel.add(plateformeLabel);
        plateformePanel.add(listePlateforme);
        panneau.add(plateformePanel);
        
        panneau.add(Box.createRigidArea(new Dimension(0, 30)));
        
        JButton boutonJouer = new JButton("JOUER (Anti-Ban Actif)");
        boutonJouer.setAlignmentX(Component.CENTER_ALIGNMENT);
        boutonJouer.setFont(new Font("Arial", Font.BOLD, 18));
        boutonJouer.setBackground(new Color(50, 150, 50)); 
        boutonJouer.setForeground(Color.WHITE);
        boutonJouer.setFocusPainted(false); 
        
        boutonJouer.addActionListener(e -> {
            boutonJouer.setText("Lancement en cours...");
            boutonJouer.setBackground(Color.GRAY);
            boutonJouer.setEnabled(false); 
            
            String choixRam = (String) listeRam.getSelectedItem();
            String choixPlateforme = (String) listePlateforme.getSelectedItem();
            
            prefs.put("ram_choisie", choixRam);
            prefs.put("plateforme_choisie", choixPlateforme);
            
            String argumentRam = "-Xmx2G"; 
            if (choixRam != null) {
                if (choixRam.equals("1 Go")) argumentRam = "-Xmx1G";
                if (choixRam.equals("2 Go")) argumentRam = "-Xmx2G";
                if (choixRam.equals("3 Go")) argumentRam = "-Xmx3G";
                if (choixRam.equals("4 Go")) argumentRam = "-Xmx4G";
                if (choixRam.equals("8 Go")) argumentRam = "-Xmx8G";
            }
            
            String dossierJeu = "."; 
            creerFichierTweaks(dossierJeu);
            lancerSpiralKnights(dossierJeu, argumentRam, choixPlateforme);
        });
        
        panneau.add(boutonJouer);
        fenetre.add(panneau);
        fenetre.setVisible(true);
    }

    private static void creerFichierTweaks(String cheminDossier) {
        File fichierConfig = new File(cheminDossier, "tweaks.yml");
        String contenuYaml = "interpolation: 3\ninputbuffer: 1\n";
        try (FileWriter writer = new FileWriter(fichierConfig)) {
            writer.write(contenuYaml);
            System.out.println("[Succès] Fichier tweaks.yml sécurisé généré.");
        } catch (IOException e) {
            System.err.println("[Erreur] Impossible de créer tweaks.yml : " + e.getMessage());
        }
    }

    private static void lancerSpiralKnights(String cheminDossier, String argumentRam, String plateforme) {
        try {
            ProcessBuilder pb;
            
            if (plateforme.equals("Steam")) {
                System.out.println("Lancement via Steam détecté...");
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    pb = new ProcessBuilder("cmd", "/c", "start", "steam://rungameid/99900");
                } else {
                    pb = new ProcessBuilder("xdg-open", "steam://rungameid/99900"); 
                }
            } else {
                System.out.println("Lancement Direct (Bypass Getdown) détecté...");
                
                // Détection de l'OS pour le séparateur de fichiers (Windows = ";" / Mac-Linux = ":")
                String os = System.getProperty("os.name").toLowerCase();
                String sep = os.contains("win") ? ";" : ":";
                
                // Construction du Classpath (liste de tous les fichiers du jeu)
                String classpath = "./code/config.jar" + sep +
                                   "./code/projectx-config.jar" + sep +
                                   "./code/projectx-pcode.jar" + sep +
                                   "./code/lwjgl.jar" + sep +
                                   "./code/lwjgl_util.jar" + sep +
                                   "./code/jinput.jar" + sep +
                                   "./code/jutils.jar" + sep +
                                   "./code/jshortcut.jar" + sep +
                                   "./code/commons-beanutils.jar" + sep +
                                   "./code/commons-digester.jar" + sep +
                                   "./code/commons-logging.jar";

                // La commande magique qui lance le jeu directement
                pb = new ProcessBuilder(
                    "java", 
                    argumentRam,
                    "-classpath", classpath,
                    "-Dcom.threerings.getdown=false", // On désactive Getdown
                    "-Djava.library.path=./native",   // Fichiers vitaux 3D
                    "-Dorg.lwjgl.util.NoChecks=true",
                    "-Dsun.java2d.d3d=false",
                    "-Dappdir=.",
                    "-Dresource_dir=./rsrc",
                    "com.threerings.projectx.client.ProjectXApp" // Le moteur de SK
                );
                pb.directory(new File(cheminDossier));
            }
            
            pb.inheritIO(); 
            pb.start(); 
            System.exit(0); 
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, 
                "Erreur lors du lancement.\nAssure-toi d'être dans le dossier du jeu.", 
                "Erreur de lancement", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}