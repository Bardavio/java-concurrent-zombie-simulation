/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ZombiRegistry {

    // Mapa concurrente para registrar los zombis por ID y su contador de muertes
    private static final Map<String, AtomicInteger> zombiMuertes = new ConcurrentHashMap<>();
    // Método para registrar una muerte para un zombi
    public static void registrarMuerte(String zombiId) {
        zombiMuertes.computeIfAbsent(zombiId, id -> new AtomicInteger(0)).incrementAndGet();
    }

    // Método para obtener el top 3 de zombis con más muertes
    public static List<String> getTopZombis() {
        return zombiMuertes.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().get(), a.getValue().get()))
                .limit(3)
                .map(entry -> entry.getKey() + " (" + entry.getValue().get() + " muertes)")
                .toList();
    }
}
