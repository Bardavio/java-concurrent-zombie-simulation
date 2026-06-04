/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.karimysergio.pl1;


import java.io.*;
import java.net.*;
import java.util.List;

// Clase servidor que acepta conexiones TCP y responde con datos en tiempo real
public class ServidorDistribuido {

    private static final int PUERTO = 5000;
    private final Refugio refugio;
    private final Tunel[] tuneles;
    private final ZonaInsegura[] zonas;
    private final ControladorApocalipsis controlador;

    public ServidorDistribuido(Refugio refugio, Tunel[] tuneles, ZonaInsegura[] zonas, ControladorApocalipsis controlador) {
        this.refugio = refugio;
        this.tuneles = tuneles;
        this.zonas = zonas;
        this.controlador = controlador;
    }

    //Crea un socket con el puerto 5000, y cuando un cliente se conecta crea un hiloCliente
    public void iniciar() throws IOException {
        ServerSocket servidor = new ServerSocket(PUERTO);
        while (true) {
            Socket socketCliente = servidor.accept();
            new HiloCliente(socketCliente, refugio, tuneles, zonas, controlador).start();
        }
    }

    // Clase interna para atender a cada cliente en un hilo independiente
    private static class HiloCliente extends Thread {

        private final Socket socket;
        private final Refugio refugio;
        private final Tunel[] tuneles;
        private final ZonaInsegura[] zonas;
        private final ControladorApocalipsis controlador;

        public HiloCliente(Socket socket, Refugio refugio, Tunel[] tuneles, ZonaInsegura[] zonas, ControladorApocalipsis controlador) {
            this.socket = socket;
            this.refugio = refugio;
            this.tuneles = tuneles;
            this.zonas = zonas;
            this.controlador = controlador;
        }

        @Override
        public void run() {
            try (
                    DataInputStream entrada = new DataInputStream(socket.getInputStream()); //lo que el cliente le escribe
                     DataOutputStream salida = new DataOutputStream(socket.getOutputStream()); //lo que responde
                    ) {
                while (true) {
                    String comando = entrada.readUTF();  //lo que recibe del cliente, puede ser datos o toggle(pausar)
                    if (comando.equals("datos")) {
                        StringBuilder estado = new StringBuilder(); //Si son datos StringBuilder (cadena de texto largas de forma eficiente)
                        estado.append("=== ESTADO ACTUAL ===\n");
                        estado.append("Humanos en refugio: ").append(
                                refugio.getHumanosZonaComun().size()
                                + refugio.getHumanosZonaDescanso().size()
                                + refugio.getHumanosComedor().size()
                        ).append("\n");
                        for (int i = 0; i < tuneles.length; i++) {
                            estado.append("Túnel ").append(i).append(": ").append(tuneles[i].getHumanosEnEspera().size() + tuneles[i].getHumanosConPrio().size());
                            if (tuneles[i].getHumanoEnTunel() != null) {
                                estado.append(" + 1 en túnel");
                            }
                            estado.append("\n");
                        }
                        for (int i = 0; i < zonas.length; i++) {
                            estado.append("Zona ").append(i).append(": ")
                                    .append(zonas[i].getColeccionHumanos().size()).append(" humanos, ")
                                    .append(zonas[i].getColeccionZombis().size()).append(" zombis\n");
                        }
                        List<String> topZombis = ZombiRegistry.getTopZombis();
                        estado.append("Top 3 zombis más letales:\n");
                        for (String z : topZombis) {
                            estado.append(" - ").append(z).append("\n");
                        }
                        estado.append("Estado del sistema: ").append(controlador.getPausado() ? "PAUSADO" : "EJECUTANDO").append("\n");
                        salida.writeUTF(estado.toString());
                    } else if (comando.equals("toggle")) { //si es toggle se ha dado al boton de pausar
                        if (controlador.getPausado()) {
                            controlador.reanudar();
                        } else {
                            controlador.pausar();
                        }
                        salida.writeUTF("Estado cambiado.");
                    } else {
                        salida.writeUTF("Comando desconocido.");
                    }
                    salida.flush();
                }
            } catch (IOException e) {
                // Se desconecta el cliente
            }
        }
    }
}
