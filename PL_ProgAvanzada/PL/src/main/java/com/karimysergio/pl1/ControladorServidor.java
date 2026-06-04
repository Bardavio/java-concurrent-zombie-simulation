/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;

import java.io.IOException;


public class ControladorServidor extends Thread {

    private final Refugio refugio;
    private final Tunel[] tuneles;
    private final ZonaInsegura[] zonas;
    private final ControladorApocalipsis controladorApocalipsis;
    private ServidorDistribuido servidor;

    public ControladorServidor(Refugio refugio, Tunel[] tuneles, ZonaInsegura[] zonas, ControladorApocalipsis controladorApocalipsis) {
        this.refugio = refugio;
        this.tuneles = tuneles;
        this.zonas = zonas;
        this.controladorApocalipsis = controladorApocalipsis;
        this.servidor = new ServidorDistribuido(refugio, tuneles, zonas, controladorApocalipsis);
    }

    @Override
    public void run() {
        try {
            servidor.iniciar();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
