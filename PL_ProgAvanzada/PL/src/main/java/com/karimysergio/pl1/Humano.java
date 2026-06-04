/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;

import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Humano extends Thread implements Personaje {

    private final String id;
    private final int idNumerico;
    private final Refugio refugio;
    private final Tunel[] tuneles;
    private final ZonaInsegura[] zonas;
    private final Random random = new Random();
    private boolean herido = false;
    private boolean muerto = false;
    private AtomicBoolean enCombate = new AtomicBoolean(false);
    private final ReentrantLock finAtaque = new ReentrantLock();
    private Condition finAtaqueCond = finAtaque.newCondition();
    private ControladorApocalipsis controladorApocalipsis;

    public Humano(int num, Refugio refugio, Tunel[] tuneles, ZonaInsegura[] zonas, ControladorApocalipsis controladorApocalipsis) {
        this.id = String.format("H%04d", num);
        this.idNumerico = num;
        this.refugio = refugio;
        this.tuneles = tuneles;
        this.zonas = zonas;
        this.controladorApocalipsis = controladorApocalipsis;
    }

    @Override
    public String getPersonajeId() {
        return id;
    }

    public void setHerido(boolean estado) {
        this.herido = estado;
    }

    public void setMuerto(boolean estado) {
        this.muerto = estado;
    }

    public boolean estaHerido() {
        return herido;
    }

    public boolean estaMuerto() {
        return muerto;
    }

    public AtomicBoolean getEnCombate() {
        return enCombate;
    }

    public void setEnCombate(boolean enCombate) {
        this.enCombate = new AtomicBoolean(enCombate);
    }

    private void esperarFinAtaque() throws InterruptedException {
        try {
            finAtaque.lock();
            // Dormir hilo humano y esperar al veredicto
            finAtaqueCond.await();
        } finally {
            finAtaque.unlock();
        }
    }

    public void acabarAtaque() throws InterruptedException {
        try {
            finAtaque.lock();
            // Despertar hilo humano
            finAtaqueCond.signal();
        } finally {
            finAtaque.unlock();
        }
    }

    @Override
    public void run() {
        try {
            while (!muerto) {
                controladorApocalipsis.esperarSiPausado();
                // 1. Zona común
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    refugio.entrarZonaComun(this);
                });
                // 2. Elegir túnel
                Tunel tunel = tuneles[random.nextInt(tuneles.length)];
                Utils.logEvent(id + " ha elegido el " + tunel.getNombre());
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    refugio.salirZonaComun(this);
                });
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    try {
                        tunel.entrarGrupo(this);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    try {
                        tunel.entrarTunel(this);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                // 3. Elegir zona insegura
                ZonaInsegura zona = tunel.getZonaTunel();
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    zona.entrarHumano(this);
                });
                // 4. Estar en la zona (3–5s), pero puedo ser interrumpido si me hieren
                try {
                    // Compruebo si estoy siendo atacado
                    if (enCombate.get()) {
                        Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                            try {
                                esperarFinAtaque();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        });
                    } else {
                        // Si no estoy siendo atacado, puedo recoger comida
                        Utils.waitForMinMax(3000, 5000);
                    }
                    // Comprobar si me han atacado mientras recogía comida
                    if (enCombate.get()) {
                        Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                            try {
                                esperarFinAtaque();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        });
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    return;
                }
                controladorApocalipsis.esperarSiPausado();
                if (herido) {
                    Utils.logEvent(id + " fue herido mientras estaba en la zona y huye rápidamente.");
                } else if (muerto) {
                    Utils.logEvent(id + " ha muerto en la " + zona.getNombre());
                    Zombi nuevoZombi = new Zombi(idNumerico, zonas, controladorApocalipsis);
                    nuevoZombi.start();
                    return;
                }
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    try {
                        if (enCombate.get()) {
                            // No salir si está en combate
                            esperarFinAtaque();
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    zona.salirHumano(this);
                }
                );
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    try {
                        tunel.volverAlRefugio(this);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    refugio.entrarZonaDescanso(this);
                });
                if (!herido) {
                    Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                        Utils.logEvent(id + " no tiene altercados con Zombis");
                        refugio.depositarComida(this);
                    });
                }
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    refugio.salirZonaDescanso(this);
                });
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    refugio.accederComedor(this);
                });
                Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                    refugio.salirComedor(this);
                });
                if (herido) {
                    Utils.checkPauseAndExecute(controladorApocalipsis, () -> {
                        refugio.entrarZonaDescansoYRecuperar(this);
                    });
                    herido = false;
                }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
