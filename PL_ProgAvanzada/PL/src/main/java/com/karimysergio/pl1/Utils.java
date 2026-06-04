/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;

import java.awt.Color;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Random;
import java.util.stream.Collectors;


public class Utils {
    // Nombre archivo de logs
    private static final String FILE_NAME = "apocalipsis.txt";
    
    // Esperar en milisegundos
    public static void waitFor(Integer miliseconds) throws InterruptedException {
        Thread.sleep(miliseconds);
    }
    
    // Esperar un tiempo en milisegundos aleatorio entre el minimo y el maximo (inclusive)
    public static void waitForMinMax(Integer min, Integer max) throws InterruptedException {
        Random random = new Random();
        Thread.sleep(random.nextInt(max - min + 1) + min);
    }
    
    // Mostrar/escribir log
    public synchronized static void logEvent(String text) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String linea = timestamp + " " + text;
        System.out.println(linea);
        // TODO: Meter lógica para también guardar el STDOUT en un fichero
        try (FileWriter fw = new FileWriter(FILE_NAME, true)) {
            fw.write(linea + System.lineSeparator());
        } catch (IOException e) {
            System.err.println("Error escribiendo en el log: " + e.getMessage());
        }
    }

    public static void checkPauseAndExecute(ControladorApocalipsis controlador, Runnable tarea) throws InterruptedException {
        controlador.esperarSiPausado();
        tarea.run();
    }

    public static Color getColorFromHex(String hexCode) {
        return Color.decode(hexCode);
    }
    
      // Aceptamos un tipo genérico que implemente la interface :)
    public static String getPersonajesIds(Collection<? extends Personaje> personajes) {
        return personajes.stream()
                .map(Personaje::getPersonajeId)
                .collect(Collectors.joining(", "));
    }

}
