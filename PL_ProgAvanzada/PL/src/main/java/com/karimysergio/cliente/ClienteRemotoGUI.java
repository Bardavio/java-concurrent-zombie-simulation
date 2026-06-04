/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.cliente;

import com.karimysergio.pl1.Utils;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ClienteRemotoGUI extends JFrame {

    private JTextArea campoRefugio = new JTextArea(1, 3);
    private JTextArea[] camposTuneles = new JTextArea[4];
    private JTextArea[] camposHumanosZonas = new JTextArea[4];
    private JTextArea[] camposZombisZonas = new JTextArea[4];
    private JTextArea areaRanking = new JTextArea(3, 20);
    private JButton botonToggle = new JButton("Pausar ejecución");
    private boolean estaPausado = false;
    private DataOutputStream salida;
    private DataInputStream entrada;

    public ClienteRemotoGUI() {
        setTitle("Apocalipsis Zombi - Remoto");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 600);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);
        setLocationRelativeTo(null);
        Font fuenteMonoespaciada = new Font("Monospaced", Font.PLAIN, 14);
        JPanel panelContenido = new JPanel();
        panelContenido.setLayout(new GridLayout(6, 1, 5, 5));
        panelContenido.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        campoRefugio = configurarArea(campoRefugio, fuenteMonoespaciada);
        JPanel panelRefugio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRefugio.add(new JLabel("Número de humanos en el refugio"));
        panelRefugio.add(campoRefugio);
        panelContenido.add(panelRefugio);
        JPanel panelTuneles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTuneles.add(new JLabel("Número de humanos en los túneles"));
        for (int i = 0; i < 4; i++) {
            camposTuneles[i] = configurarArea(new JTextArea(1, 3), fuenteMonoespaciada);
            panelTuneles.add(camposTuneles[i]);
        }
        panelContenido.add(panelTuneles);
        JPanel panelHumanosZonas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelHumanosZonas.add(new JLabel("Número de humanos las zonas de riesgo"));
        for (int i = 0; i < 4; i++) {
            camposHumanosZonas[i] = configurarArea(new JTextArea(1, 3), fuenteMonoespaciada);
            panelHumanosZonas.add(camposHumanosZonas[i]);
        }
        panelContenido.add(panelHumanosZonas);

        JPanel panelZombisZonas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelZombisZonas.add(new JLabel("Número de zombis en las zonas de riesgo"));
        for (int i = 0; i < 4; i++) {
            camposZombisZonas[i] = configurarArea(new JTextArea(1, 3), fuenteMonoespaciada);
            panelZombisZonas.add(camposZombisZonas[i]);
        }
        panelContenido.add(panelZombisZonas);

        JPanel panelRanking = new JPanel(new BorderLayout());
        JLabel etiquetaRanking = new JLabel("Zombis más letales");
        areaRanking.setEditable(false);
        areaRanking.setFocusable(false);
        areaRanking.setFont(fuenteMonoespaciada);
        areaRanking.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        areaRanking.setRows(3);
        panelRanking.add(etiquetaRanking, BorderLayout.NORTH);
        panelRanking.add(new JScrollPane(areaRanking), BorderLayout.CENTER);
        panelContenido.add(panelRanking);

        JPanel panelBoton = new JPanel();
        botonToggle.setFont(fuenteMonoespaciada);
        botonToggle.setFocusPainted(false);
        botonToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonToggle.setBackground(Utils.getColorFromHex("#60B5FF"));
        panelBoton.add(botonToggle);
        panelContenido.add(panelBoton);

        add(panelContenido, BorderLayout.CENTER);

        new Thread(this::conectarServidor).start();
    }

    private JTextArea configurarArea(JTextArea area, Font fuente) {
        area.setEditable(false);
        area.setFocusable(false);
        area.setFont(fuente);
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        area.setMargin(new Insets(2, 5, 2, 5));
        return area;
    }

    private void conectarServidor() { //Actua como cliente
        try {
            Socket socket = new Socket("localhost", 5000);  //crea el coket
            salida = new DataOutputStream(socket.getOutputStream());
            entrada = new DataInputStream(socket.getInputStream());

            botonToggle.addActionListener(e -> { //si da al boton se pausa (toggle en servidor)
                try {
                    estaPausado = !estaPausado;
                    botonToggle.setText(estaPausado ? "Continuar Ejecución" : "Pausar Ejecución");
                    salida.writeUTF("toggle");
                    salida.flush();
                    entrada.readUTF();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });

            while (true) {  //si no da al boton se actualiza (peticion al servidor cada medio segundo)
                salida.writeUTF("datos");
                salida.flush();
                String respuesta = entrada.readUTF();
                actualizarGUI(respuesta);
                Thread.sleep(500);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No se pudo conectar al servidor.");
            System.exit(1);
        }
    }

    private void actualizarGUI(String datos) { //función para actualizar los datos con lo recibido del servidor
        String[] lineas = datos.split("\n");

        campoRefugio.setText(lineas[1].replaceAll("[^0-9]", ""));

        for (int i = 0; i < 4; i++) {
            String linea = lineas[2 + i];
            int total = 0;
            if (linea.contains("+")) {
                String[] partes = linea.split(":")[1].split("\\+");
                total += Integer.parseInt(partes[0].trim());
                total += 1;
            } else {
                total = Integer.parseInt(linea.split(":")[1].trim());
            }
            camposTuneles[i].setText(String.valueOf(total));
        }

        for (int i = 0; i < 4; i++) {
            String linea = lineas[6 + i];
            String[] partes = linea.split(":")[1].split(",");
            int humanos = Integer.parseInt(partes[0].replaceAll("[^0-9]", ""));
            int zombis = Integer.parseInt(partes[1].replaceAll("[^0-9]", ""));
            camposHumanosZonas[i].setText(String.valueOf(humanos));
            camposZombisZonas[i].setText(String.valueOf(zombis));
        }

        StringBuilder ranking = new StringBuilder();
        for (int i = 11; i < lineas.length; i++) {
            if (lineas[i].startsWith("Estado del sistema:")) {
                break;
            }
            ranking.append(lineas[i]).append("\n");
        }
        areaRanking.setText(ranking.toString().trim());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ClienteRemotoGUI gui = new ClienteRemotoGUI();
            gui.setVisible(true);
        });
    }
}
