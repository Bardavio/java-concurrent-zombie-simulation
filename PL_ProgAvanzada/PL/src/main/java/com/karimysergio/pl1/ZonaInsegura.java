/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;


import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class ZonaInsegura {

    private final String nombre;
    private final CopyOnWriteArrayList<Humano> coleccionHumanos = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<Zombi> coleccionZombis = new CopyOnWriteArrayList<>();
    private final Random random = new Random();

    public ZonaInsegura(String nombre, ZonaInsegura[] zonas) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void entrarHumano(Humano humano) {
        Utils.logEvent(humano.getPersonajeId() + " entra a la " + nombre);
        coleccionHumanos.add(humano);
    }

    public void salirHumano(Humano humano) {
        Utils.logEvent(humano.getPersonajeId() + " sale de la " + nombre);
        coleccionHumanos.remove(humano);
    }

    public void entrarZombi(Zombi zombi) {
        Utils.logEvent(zombi.getPersonajeId() + " entra en la " + nombre);
        coleccionZombis.add(zombi);
    }

    public void salirZombi(Zombi zombi) {
        Utils.logEvent(zombi.getPersonajeId() + " sale de la " + nombre);
        coleccionZombis.remove(zombi);
    }

    public void atacar(Zombi zombi) throws InterruptedException {
        Optional<Humano> posibleVictima = coleccionHumanos.isEmpty() ? Optional.empty() : Optional.of(coleccionHumanos.get(random.nextInt(coleccionHumanos.size())));
        zombi.atacar(posibleVictima, this);
    }

    public CopyOnWriteArrayList<Humano> getColeccionHumanos() {
        return coleccionHumanos;
    }

    public CopyOnWriteArrayList<Zombi> getColeccionZombis() {
        return coleccionZombis;
    }

    public void removeHumanoFromCOWArrayList(Humano h) {
        coleccionHumanos.remove(h);
    }

}
