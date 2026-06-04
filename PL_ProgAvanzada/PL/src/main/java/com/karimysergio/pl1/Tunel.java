/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Tunel {

    private final String nombre;
    private final CyclicBarrier barreraEntrada = new CyclicBarrier(3); // Esperar 3 humanos
    private ReentrantLock tunelOcupado = new ReentrantLock(true);
    private Condition cederTunel = tunelOcupado.newCondition();
    private ZonaInsegura zonaTunel;
    private Humano humanoEnTunel;
    private CopyOnWriteArraySet<Humano> humanosEnEspera = new CopyOnWriteArraySet<Humano>();
    private CopyOnWriteArraySet<Humano> humanosConPrio = new CopyOnWriteArraySet<Humano>();

    public Tunel(String nombre, ZonaInsegura zona) {
        this.nombre = nombre;
        this.zonaTunel = zona;
    }

    public ZonaInsegura getZonaTunel() {
        return zonaTunel;
    }

    public void setZonaTunel(ZonaInsegura zonaTunel) {
        this.zonaTunel = zonaTunel;
    }

    public String getNombre() {
        return nombre;
    }

    public void entrarTunel(Humano humano) throws InterruptedException {
        tunelOcupado.lock();
        try {
            while (humanosConPrio.size() > 0) {
                Utils.logEvent(humano.getPersonajeId() + " cede el turno a un humano con prioridad.");
                cederTunel.await();
            }
            humanoEnTunel = humano;
            humanosEnEspera.remove(humano);
            Utils.logEvent(humano.getPersonajeId() + " entra al " + nombre);
            Utils.waitFor(1000);
            Utils.logEvent(humano.getPersonajeId() + " sale del " + nombre);
        } finally {
            humanoEnTunel = null;
            tunelOcupado.unlock();

        }

    }

    public void entrarGrupo(Humano humano) throws InterruptedException {
        try {
            humanosEnEspera.add(humano);
            Utils.logEvent(humano.getPersonajeId() + " espera a formar grupo en el " + nombre + " (" + (barreraEntrada.getNumberWaiting() + 1) + "/" + barreraEntrada.getParties() + ")");
            // Esperar a formar grupo
            barreraEntrada.await();
        } catch (BrokenBarrierException e) {
            e.printStackTrace();
        }
    }

    public void volverAlRefugio(Humano humano) throws InterruptedException {
        try {
            humanosConPrio.add(humano);
            tunelOcupado.lock();
            humanosConPrio.remove(humano);
            humanoEnTunel = humano;
            Utils.logEvent(humano.getPersonajeId() + " regresa al refugio.");
            Utils.waitFor(1000);

            cederTunel.signalAll();
        } finally {
            humanoEnTunel = null;
            tunelOcupado.unlock();
        }
    }

    public CopyOnWriteArraySet<Humano> getHumanosConPrio() {
        return humanosConPrio;
    }

    public CopyOnWriteArraySet<Humano> getHumanosEnEspera() {
        return humanosEnEspera;
    }

    public Humano getHumanoEnTunel() {
        return humanoEnTunel;
    }

}
