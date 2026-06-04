/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;


import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Semaphore;

public class Refugio {

    private final Semaphore semaforoComida = new Semaphore(0, true); // FIFO
    private CopyOnWriteArrayList humanosZonaComun = new CopyOnWriteArrayList<Humano>();
    private CopyOnWriteArrayList humanosComedor = new CopyOnWriteArrayList<Humano>();
    private CopyOnWriteArrayList humanosZonaDescanso = new CopyOnWriteArrayList<Humano>();

    // Zona Común antes de salir al exterior 
    public void entrarZonaComun(Humano h) {
        try {
            humanosZonaComun.add(h);
            Utils.logEvent(h.getPersonajeId() + " está en la zona común.");
            Utils.waitForMinMax(1000, 2000);
        } catch (InterruptedException error) {
            System.out.println("[!] Error entrando zona común: " + error.getMessage());
        }
    }

    public void salirZonaComun(Humano h) {
        humanosZonaComun.remove(h);
    }

    // Descansar después de volver de zona insegura
    public void entrarZonaDescanso(Humano h) {
        try {
            humanosZonaDescanso.add(h);
            Utils.logEvent(h.getPersonajeId() + " descansa.");
            Utils.waitForMinMax(2000, 4000);
        } catch (InterruptedException error) {
            System.out.println("[!] Error entrando zona de descanso: " + error.getMessage());
        }
    }

    public void salirZonaDescanso(Humano h) {
        humanosZonaDescanso.remove(h);
    }

    // Comer si hay comida 
    public void accederComedor(Humano h) {
        try {
            humanosComedor.add(h);
            semaforoComida.acquire(); // Espera hasta que haya comida disponible
            Utils.logEvent(h.getPersonajeId() + " come 1 pieza, Quedan: " + semaforoComida.availablePermits());
            Utils.waitForMinMax(3000, 5000);
        } catch (InterruptedException error) {
            System.out.println("[!] Error en comedor: " + error.getMessage());

        }
    }

    public void salirComedor(Humano h) {
        humanosComedor.remove(h);
    }

    //Se recupera si le han herido
    public void entrarZonaDescansoYRecuperar(Humano h) {
        try {
            humanosZonaDescanso.add(h);
            Utils.logEvent(h.getPersonajeId() + " se recupera.");
            Utils.waitForMinMax(3000, 5000);
        } catch (InterruptedException error) {
            System.out.println("[!] Error entrando zona de descanso: " + error.getMessage());
        }
    }

    public void salirZonaDescansoYRecuperar(Humano h) {
        humanosZonaDescanso.remove(h);
    }

    // Añadir comida al refugios
    public void depositarComida(Humano h) {
        semaforoComida.release(2); // Permite que dos humanos puedan comer
        Utils.logEvent(h.getPersonajeId() + " deposita comida. Ahora hay: " + semaforoComida.availablePermits());
    }

    public CopyOnWriteArrayList getHumanosZonaComun() {
        return humanosZonaComun;
    }

    public void setHumanosZonaComun(CopyOnWriteArrayList humanosZonaComun) {
        this.humanosZonaComun = humanosZonaComun;
    }

    public CopyOnWriteArrayList getHumanosComedor() {
        return humanosComedor;
    }

    public void setHumanosComedor(CopyOnWriteArrayList humanosComedor) {
        this.humanosComedor = humanosComedor;
    }

    public CopyOnWriteArrayList getHumanosZonaDescanso() {
        return humanosZonaDescanso;
    }

    public void setHumanosZonaDescanso(CopyOnWriteArrayList humanosZonaDescanso) {
        this.humanosZonaDescanso = humanosZonaDescanso;
    }

    public int getComida() {
        return semaforoComida.availablePermits();
    }

}
