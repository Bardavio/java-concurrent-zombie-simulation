/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.karimysergio.pl1;

public class Main {

    public static void main(String[] args) {
        ControladorApocalipsis controladorApocalipsis = new ControladorApocalipsis();
        Refugio refugio = new Refugio();
        Tunel[] tuneles = new Tunel[4];
        ZonaInsegura[] zonas = new ZonaInsegura[4];
        for (int i = 0; i < zonas.length; i++) {
            zonas[i] = new ZonaInsegura("Zona " + i, zonas);
            tuneles[i] = new Tunel("Túnel " + i, zonas[i]);
        }
        new ControladorHumano(refugio, tuneles, zonas, controladorApocalipsis).start();
        new ControladorZombi(zonas, controladorApocalipsis).start();
        ApocalipsisGUI gui = new ApocalipsisGUI(refugio, tuneles, zonas, controladorApocalipsis);
        gui.setVisible(true);

        new ControladorServidor(refugio, tuneles, zonas, controladorApocalipsis).start();

    }
}
