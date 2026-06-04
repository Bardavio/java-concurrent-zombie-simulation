/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;


public class ControladorHumano extends Thread {

    private final Refugio refugio;
    private final Tunel[] tuneles;
    private final ZonaInsegura[] zonas;
    private final ControladorApocalipsis controladorApocalipsis;

    public ControladorHumano(Refugio refugio, Tunel[] tuneles, ZonaInsegura[] zonas, ControladorApocalipsis controladorApocalipsis) {
        this.refugio = refugio;
        this.tuneles = tuneles;
        this.zonas = zonas;
        this.controladorApocalipsis = controladorApocalipsis;
    }

    @Override
    public void run() {
        int contador = 0;
        //Va creando humanos entre 0,5 y 2 segundos
        while (contador < 10000) {
            controladorApocalipsis.esperarSiPausado();
            Humano h = new Humano(contador + 1, refugio, tuneles, zonas, controladorApocalipsis);
            contador++;
            h.start();
            try {
                Utils.waitForMinMax(500, 2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
