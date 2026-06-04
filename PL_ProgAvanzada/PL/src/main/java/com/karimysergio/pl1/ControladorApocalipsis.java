package com.karimysergio.pl1;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Condition;


public class ControladorApocalipsis {

    private final Lock lock = new ReentrantLock(true);
    private final Condition reanudarCond = lock.newCondition();
    private boolean pausado = false;

    public ControladorApocalipsis(){};

    public void pausar() {
        lock.lock();
        try {
            pausado = true;
        } finally {
            lock.unlock();
        }
    }

    public void reanudar() {
        lock.lock();
        try {
            pausado = false;
            reanudarCond.signalAll(); // Despierta a todos los hilos pausados
        } finally {
            lock.unlock();
        }
    }

    public void esperarSiPausado() {
        lock.lock();
        try {
            while (pausado) {
                reanudarCond.await(); // Espera hasta que se reanude
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            lock.unlock();
        }
    }
    
    // No hace falta sincronizar la lectura si la modificación está protegida
    public boolean getPausado() {
        return pausado;
    }
}
