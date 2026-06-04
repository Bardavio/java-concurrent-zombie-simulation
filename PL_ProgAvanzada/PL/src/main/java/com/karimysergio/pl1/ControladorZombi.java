/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;


public class ControladorZombi extends Thread {

    private final ZonaInsegura[] zonas;
    private ControladorApocalipsis controladorApocalipsis;

    public ControladorZombi(ZonaInsegura[] zonas, ControladorApocalipsis controladorApocalipsis) {
        this.zonas = zonas;
        this.controladorApocalipsis = controladorApocalipsis;
    }

    @Override //Crea el paciente ceros
    public void run() {
        controladorApocalipsis.esperarSiPausado();
        Zombi pacienteCero = new Zombi(0, zonas, controladorApocalipsis);
        pacienteCero.start();
    }

}
