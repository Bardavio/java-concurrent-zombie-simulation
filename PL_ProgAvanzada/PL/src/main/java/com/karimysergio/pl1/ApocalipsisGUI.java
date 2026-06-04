package com.karimysergio.pl1;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.TitledBorder;

public class ApocalipsisGUI extends JFrame {

    private Refugio refugio;
    private Tunel[] tuneles;
    private ZonaInsegura[] zonasInseguras;
    private ControladorApocalipsis controladorApocalipsis;
    // Refugio
    private JTextArea areaZonaDescanso;
    private JTextArea areaZonaComun;
    private JTextArea areaComedor;
    private JTextField comidaField;
    // Tuneles
    private JTextArea tunel0Espera;
    private JTextArea tunel0;
    private JTextArea tunel0EsperaPrio;

    private JTextArea tunel1Espera;
    private JTextArea tunel1;
    private JTextArea tunel1EsperaPrio;

    private JTextArea tunel2Espera;
    private JTextArea tunel2;
    private JTextArea tunel2EsperaPrio;

    private JTextArea tunel3Espera;
    private JTextArea tunel3;
    private JTextArea tunel3EsperaPrio;
    // Zonas Inseguras
    private JTextArea zonaInsegura0;
    private JTextArea zonaInsegura1;
    private JTextArea zonaInsegura2;
    private JTextArea zonaInsegura3;

    private BotonPausa pausarBtn;

    public ApocalipsisGUI(Refugio refugio, Tunel[] tuneles, ZonaInsegura[] zonas, ControladorApocalipsis c) {
        this.refugio = refugio;
        this.tuneles = tuneles;
        this.zonasInseguras = zonas;
        this.comidaField = new JTextField(String.valueOf(refugio.getComida()), 4);
        this.controladorApocalipsis = c;

        setTitle("Apocalipsis Zombi");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel principal con los 3 subpaneles
        JPanel centro = new JPanel(new GridLayout(1, 3));
        centro.add(crearPanelRefugio());
        centro.add(crearPanelTuneles());
        centro.add(crearPanelZonaRiesgo());
        add(centro, BorderLayout.CENTER);

        // Panel inferior con botón
        this.pausarBtn = new BotonPausa("Pausar", controladorApocalipsis);
        pausarBtn.setPreferredSize(new Dimension(100, 30));
        JPanel inferior = new JPanel();
        inferior.add(pausarBtn);
        add(inferior, BorderLayout.SOUTH);
        setVisible(true);
        // Timer de actualización
        new Timer(100, e -> actualizarTextos()).start();
    }

    private JPanel crearPanelRefugio() {
        JPanel panel = new JPanel(new GridLayout(3, 1));
        areaZonaDescanso = new JTextArea();
        areaZonaDescanso.setBackground(Utils.getColorFromHex("#F4F8D3"));
        panel.add(crearSubpanel("Descanso", areaZonaDescanso));
        panel.add(crearComedorPanel());
        areaZonaComun = new JTextArea();
        areaZonaComun.setBackground(Utils.getColorFromHex("#F4F8D3"));
        panel.add(crearSubpanel("Zona común", areaZonaComun));
        return panel;
    }

    private JPanel crearComedorPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel tituloLabel = new JLabel("Comedor", JLabel.CENTER);
        tituloLabel.setFont(new Font("Arial", Font.BOLD, 14));
        tituloLabel.setOpaque(true);
        tituloLabel.setBackground(Color.LIGHT_GRAY);
        panel.add(tituloLabel, BorderLayout.NORTH);
        areaComedor = new JTextArea();
        areaComedor.setBackground(Utils.getColorFromHex("#BBD8A3"));
        areaComedor.setEditable(false);
        areaComedor.setFocusable(false);
        panel.add(new JScrollPane(areaComedor), BorderLayout.CENTER);
        JPanel comidaPanel = new JPanel();
        comidaPanel.add(new JLabel("Comida:"));
        comidaField.setEditable(false);
        comidaField.setFocusable(false);
        comidaField.setBorder(null);
        comidaPanel.add(comidaField);
        panel.add(comidaPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelTuneles() {
        JPanel panel = new JPanel(new GridLayout(4, 1));
        panel.setBorder(BorderFactory.createTitledBorder("TÚNELES"));
        panel.setBorder(null);
        for (int i = 0; i < tuneles.length; i++) {
            JPanel panelTunel = new JPanel();
            TitledBorder border = BorderFactory.createTitledBorder("Túnel " + i);
            border.setTitleJustification(TitledBorder.CENTER);
            panelTunel.setBorder(border);
            JTextArea espera = new JTextArea();
            JTextArea dentro = new JTextArea();
            JTextArea esperaPrio = new JTextArea();
            espera.setEditable(false);
            espera.setFocusable(false);
            dentro.setEditable(false);
            dentro.setFocusable(false);
            esperaPrio.setEditable(false);
            switch (i) {
                case 0:
                    tunel0Espera = espera;
                    tunel0 = dentro;
                    tunel0EsperaPrio = esperaPrio;
                    break;
                case 1:
                    tunel1Espera = espera;
                    tunel1 = dentro;
                    tunel1EsperaPrio = esperaPrio;
                    break;
                case 2:
                    tunel2Espera = espera;
                    tunel2 = dentro;
                    tunel2EsperaPrio = esperaPrio;
                    break;
                case 3:
                    tunel3Espera = espera;
                    tunel3 = dentro;
                    tunel3EsperaPrio = esperaPrio;
                    break;
            }
            JPanel esperaPane = crearSubpanel("", espera);
            esperaPane.setPreferredSize(new Dimension(100, 100));
            panelTunel.add(esperaPane);

            JPanel dentroPane = crearSubpanel("", dentro);
            dentroPane.setPreferredSize(new Dimension(60, 20));
            panelTunel.add(dentroPane);

            JPanel prioPane = crearSubpanel("", esperaPrio);
            prioPane.setPreferredSize(new Dimension(100, 100));
            panelTunel.add(prioPane);
            panel.add(panelTunel);
        }
        return panel;
    }

    private JPanel crearPanelZonaRiesgo() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel gridPanel = new JPanel(new GridLayout(4, 1));
        JLabel tituloLabel = new JLabel("Zonas de Riesgo", JLabel.CENTER);
        tituloLabel.setFont(new Font("Arial", Font.BOLD, 14));
        tituloLabel.setOpaque(true);
        tituloLabel.setBackground(Color.LIGHT_GRAY);
        panel.add(tituloLabel, BorderLayout.NORTH);
        panel.add(gridPanel, BorderLayout.CENTER);
        panel.setBorder(null);
        for (int i = 0; i < zonasInseguras.length; i++) {
            JTextArea zonaInsegura = new JTextArea();
            zonaInsegura.setEditable(false);
            zonaInsegura.setFocusable(false);
            zonaInsegura.setBackground(Utils.getColorFromHex("#FF6363"));
            switch (i) {
                case 0:
                    zonaInsegura0 = zonaInsegura;
                    break;
                case 1:
                    zonaInsegura1 = zonaInsegura;
                    break;
                case 2:
                    zonaInsegura2 = zonaInsegura;
                    break;
                case 3:
                    zonaInsegura3 = zonaInsegura;
                    break;
            }
            gridPanel.add(crearSubpanel("", zonaInsegura));
        }
        return panel;
    }

    private JPanel crearSubpanel(String titulo, JTextArea area) {
        JPanel sub = new JPanel(new BorderLayout());
        JLabel tituloLabel = new JLabel(titulo, JLabel.CENTER);
        tituloLabel.setFont(new Font("Arial", Font.BOLD, 14));
        tituloLabel.setOpaque(true);
        tituloLabel.setBackground(Color.LIGHT_GRAY);
        sub.add(tituloLabel, BorderLayout.NORTH);
        area.setEditable(false);
        area.setFocusable(false);
        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sub.add(scrollPane, BorderLayout.CENTER);
        return sub;
    }

    private void actualizarTextos() {
        // Refugio
        areaZonaDescanso.setText(Utils.getPersonajesIds(refugio.getHumanosZonaDescanso()));
        areaZonaComun.setText(Utils.getPersonajesIds(refugio.getHumanosZonaComun()));
        areaComedor.setText(Utils.getPersonajesIds(refugio.getHumanosComedor()));
        comidaField.setText(String.valueOf(refugio.getComida()));
        // Tuneles
        tunel0Espera.setText(Utils.getPersonajesIds(tuneles[0].getHumanosEnEspera()));
        tunel0.setText(tuneles[0].getHumanoEnTunel() != null ? tuneles[0].getHumanoEnTunel().getPersonajeId() : "");
        tunel0EsperaPrio.setText(Utils.getPersonajesIds(tuneles[0].getHumanosConPrio()));

        tunel1Espera.setText(Utils.getPersonajesIds(tuneles[1].getHumanosEnEspera()));
        tunel1.setText(tuneles[1].getHumanoEnTunel() != null ? tuneles[1].getHumanoEnTunel().getPersonajeId() : "");
        tunel1EsperaPrio.setText(Utils.getPersonajesIds(tuneles[1].getHumanosConPrio()));

        tunel2Espera.setText(Utils.getPersonajesIds(tuneles[2].getHumanosEnEspera()));
        tunel2.setText(tuneles[2].getHumanoEnTunel() != null ? tuneles[2].getHumanoEnTunel().getPersonajeId() : "");
        tunel2EsperaPrio.setText(Utils.getPersonajesIds(tuneles[2].getHumanosConPrio()));

        tunel3Espera.setText(Utils.getPersonajesIds(tuneles[3].getHumanosEnEspera()));
        tunel3.setText(tuneles[3].getHumanoEnTunel() != null ? tuneles[3].getHumanoEnTunel().getPersonajeId() : "");
        tunel3EsperaPrio.setText(Utils.getPersonajesIds(tuneles[3].getHumanosConPrio()));
        // Zonas Inseguras
        String humanosZona0 = Utils.getPersonajesIds(zonasInseguras[0].getColeccionHumanos());
        String zombisZona0 = Utils.getPersonajesIds(zonasInseguras[0].getColeccionZombis());
        zonaInsegura0.setText(humanosZona0 + "\n" + zombisZona0);

        String humanosZona1 = Utils.getPersonajesIds(zonasInseguras[1].getColeccionHumanos());
        String zombisZona1 = Utils.getPersonajesIds(zonasInseguras[1].getColeccionZombis());
        zonaInsegura1.setText(humanosZona1 + "\n" + zombisZona1);

        String humanosZona2 = Utils.getPersonajesIds(zonasInseguras[2].getColeccionHumanos());
        String zombisZona2 = Utils.getPersonajesIds(zonasInseguras[2].getColeccionZombis());
        zonaInsegura2.setText(humanosZona2 + "\n" + zombisZona2);

        String humanosZona3 = Utils.getPersonajesIds(zonasInseguras[3].getColeccionHumanos());
        String zombisZona3 = Utils.getPersonajesIds(zonasInseguras[3].getColeccionZombis());
        zonaInsegura3.setText(humanosZona3 + "\n" + zombisZona3);
        
        pausarBtn.setText(controladorApocalipsis.getPausado() ? "Reanudar" : "Pausar");

    }

}
