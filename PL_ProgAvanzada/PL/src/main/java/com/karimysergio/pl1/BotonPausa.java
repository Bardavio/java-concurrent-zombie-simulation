/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;


public class BotonPausa extends JButton {

    private ControladorApocalipsis controladorApocalipsis;

    public BotonPausa(String texto, ControladorApocalipsis c) {
        super(texto);
        this.controladorApocalipsis = c;
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBackground(Utils.getColorFromHex("#60B5FF"));
        setPreferredSize(new Dimension(100, 30));
        addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (controladorApocalipsis.getPausado()) {
                    // Reanudar
                    Utils.logEvent("[+] Juego pausado, reanudando...");
                    controladorApocalipsis.reanudar();
                    setText("Pausar");
                } else {
                    // Pausar
                    Utils.logEvent("[!] Pausando juego...");
                    controladorApocalipsis.pausar();
                    setText("Reanudar");
                }

            }

        }
        );

    }

}
