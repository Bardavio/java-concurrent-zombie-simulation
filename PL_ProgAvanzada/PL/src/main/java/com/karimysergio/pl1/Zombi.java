/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;

/**
 *
 * @author SERGIO
 */
import java.util.Optional;
import java.util.Random;

public class Zombi extends Thread implements Personaje {

    private final String id;
    private final ZonaInsegura[] zonas;
    private final Random random = new Random();
    private int muertes = 0;
    private ControladorApocalipsis controladorApocalipsis;

    public Zombi(int num, ZonaInsegura[] zonas, ControladorApocalipsis controladorApocalipsis) {
        this.id = String.format("Z%04d", num);
        this.zonas = zonas;
        this.controladorApocalipsis = controladorApocalipsis;
    }

    @Override
    public String getPersonajeId() {
        return id;
    }

    public void atacar(Optional<Humano> posibleVictima, ZonaInsegura zona) throws InterruptedException {
        if (posibleVictima.isEmpty()) {
            Utils.logEvent(id + " no encuentra humanos en " + zona.getNombre());
            Utils.waitForMinMax(2000, 3000);
            return;
        }
        Humano victima = posibleVictima.get();
        if (victima.getEnCombate().get()) {
            //  Evitar que otro zombi ataque a un humano que ya esta siendo atacado
            return;
        }
        victima.setEnCombate(true);
        Utils.logEvent(victima.getPersonajeId() + " es atacado por " + id + " (muertes confirmadas: " + muertes + ").");
        Utils.waitForMinMax(500, 1500);
        if (random.nextInt(3) > 0) {
            // El humano consigue defenderse
            Utils.logEvent(victima.getPersonajeId() + " consigue defenderse de " + id);
            victima.setHerido(true);
        } else {
            Utils.logEvent(victima.getPersonajeId() + " es matado por " + id);
            victima.setMuerto(true);
            zona.removeHumanoFromCOWArrayList(victima);
            muertes++;
            ZombiRegistry.registrarMuerte(id); 
        }
        victima.setEnCombate(false);
        victima.acabarAtaque();
    }

    @Override
    public void run() {
        try {
            int ultimaZona = -1;
            while (true) {
                // Moverse aleatoriamente a una zona
                int index = random.nextInt(zonas.length);
                // Asegurar salir de la zona
                while (index == ultimaZona) {
                    index = random.nextInt(zonas.length);
                }
                ultimaZona = index;
                ZonaInsegura zona = zonas[index];
                //Entrar zona insegura
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    zona.entrarZombi(this);
                });
                // Intentar atacar
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    try {
                        zona.atacar(this);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                );
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    zona.salirZombi(this);
                }
                );
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
