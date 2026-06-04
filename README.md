# Concurrent & Distributed Simulation Engine 🧟 - Java Zombies

[![Java](https://img.shields.io/badge/Java_17-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![TCP Sockets](https://img.shields.io/badge/Networking-TCP_Sockets-blue?style=flat)](https://docs.oracle.com/javase/tutorial/networking/sockets/)
[![Swing GUI](https://img.shields.io/badge/UI-Java_Swing-orange?style=flat)](https://docs.oracle.com/javase/tutorial/uiswing/)

Este proyecto es un motor de simulación de concurrencia y computación distribuida desarrollado en **Java**. Simula un escenario de contingencia ("Apocalipsis Zombi") donde múltiples entidades independientes (humanos y zombis) se modelan como hilos activos en la **JVM**. 

El sistema demuestra la implementación práctica de primitivas de sincronización de bajo nivel y colecciones seguras para hilos, integrando una arquitectura distribuida cliente-servidor mediante **Sockets TCP** con interfaces gráficas desarrolladas en **Java Swing**.

Desarrollado para la asignatura **Programación Avanzada** en la **Universidad de Alcalá (UAH)**.

---

## 📐 Diseño y Arquitectura de la Simulación

El sistema modela una zona segura (Refugio) conectada con áreas de peligro (Zonas de Riesgo) a través de túneles de un solo sentido.

```mermaid
graph TD
    %% Entidades Hilo
    SubGraph Entidades [Entidades Activas (Hilos)]
        H[Hilo Humano]
        Z[Hilo Zombi]
    end

    %% Zonas del Refugio
    subgraph Refugio [Refugio - Zona Segura]
        ZD[Zona Descanso]
        ZC[Zona Común]
        COM[Comedor <br> Sincronizado por Semáforo]
    end

    %% Túneles
    subgraph Pasos [Túneles de Tránsito]
        T[Túnel 0-3 <br> CyclicBarrier: Grupos de 3]
    end

    %% Zonas Inseguras
    subgraph ZonasPeligro [Zonas de Riesgo]
        ZR[Zona de Riesgo 0-3 <br> Escenario de Combate]
    end

    %% Flujos y Controladores
    H --> ZC
    ZC -- "Espera de 3 en 3" --> T
    T --> ZR
    ZR -- "Si sobrevive (Trae comida)" --> T
    ZR -- "Si es atacado" --> H
    ZR -- "Si muere" --> Z
    
    %% Sockets TCP
    subgraph Red [Arquitectura de Red Distribuida]
        Server[Servidor Tomcat / Socket Server Port 5000]
        ClientApp[Cliente Remoto GUI Swing]
        Server -- "JSON Telemetría cada 500ms" --> ClientApp
        ClientApp -- "Comando Toggle (Pausar/Reanudar)" --> Server
    end
```

---

## ⚡ Implementación Concurrente (JVM Concurrency)

Para garantizar la seguridad de hilos (*thread safety*), evitar condiciones de carrera (*race conditions*) e impedir interbloqueos (*deadlocks*), el motor utiliza las siguientes primitivas avanzadas del paquete `java.util.concurrent`:

### 1. ReentrantLock & Condition (Exclusión Mutua y Estado)
* **Pausa Global:** La clase `ControladorApocalipsis` utiliza un `ReentrantLock` con orden justo (FIFO) y una variable `Condition` para suspender temporalmente la ejecución de todos los hilos activos cuando el sistema se encuentra en pausa.
* **Mapeo de Combates:** La clase `Humano` implementa un cerrojo de exclusión mutua `finAtaque` junto a una `Condition` para suspender al hilo humano mientras está siendo atacado por un zombi. El humano despierta únicamente cuando el hilo zombi termina de ejecutar su lógica de ataque y llama a `acabarAtaque()` liberando el cerrojo.

### 2. Semaphores (Productores-Consumidores Sincronizados)
* **Gestión de Alimentos:** La despensa del comedor se sincroniza mediante un `Semaphore` inicializado con **0 permisos**. 
  * **Productores (Humanos que regresan):** Depositan comida liberando 2 permisos (`semaforoComida.release(2)`).
  * **Consumidores (Humanos en comedor):** Para comer, deben adquirir un permiso (`semaforoComida.acquire()`), bloqueándose automáticamente si no hay existencias en el refugio.

### 3. CyclicBarrier (Sincronización de Barrera)
* **Agrupamiento en Túneles:** Para cruzar los túneles del refugio a la zona exterior, la clase `Tunel` utiliza una `CyclicBarrier` configurada para **3 hilos**. Los humanos que quieren salir se acumulan y esperan (`barreraEntrada.await()`) hasta formar un grupo de 3, garantizando que crucen juntos.

### 4. Colecciones Seguras para Hilos (Thread-Safe Collections)
* Para evitar excepciones de modificación concurrente (`ConcurrentModificationException`) al leer el estado de las zonas desde los hilos de renderizado o red, se utilizan estructuras sincronizadas:
  * `CopyOnWriteArrayList`: Utilizada para el listado de humanos en las diferentes zonas del refugio, realizando una copia de respaldo ante adiciones o eliminaciones.
  * `CopyOnWriteArraySet`: Utilizada para registrar a los humanos en tránsito dentro de los túneles manteniendo la unicidad de elementos.
  * `ConcurrentHashMap`: Utilizado en la clase centralizada `ZombiRegistry` para contabilizar de forma segura las bajas provocadas por cada zombi en entornos multihilo.

---

## 🌐 Arquitectura de Red y Monitorización Distribuida

* **Servidor Distribuido (`ServidorDistribuido`):** Abre un socket TCP (`ServerSocket`) en el puerto **5000** y se ejecuta en un hilo independiente del principal.
* **Multihilo de Conexión:** Por cada cliente remoto que se conecta, el servidor instancia un hilo de atención `HiloCliente` para procesar peticiones Concurrentes de forma asíncrona.
* **Protocolo de Telemetría (JSON):**
  * El cliente envía la petición `datos` al servidor.
  * El servidor recopila el estado actual de humanos en cada zona, ocupación de túneles y el ranking *Top 3* de zombis más letales, y responde con un formato JSON estructurado.
  * El cliente procesa e inyecta la información en la interfaz gráfica del cliente remoto cada 500ms.
* **Control Remoto:** La interfaz gráfica del cliente permite enviar el comando `toggle` para notificar al servidor distributed, el cual interactúa con el `ControladorApocalipsis` para pausar o reanudar la simulación global en caliente.

---

## 🚀 Guía de Despliegue y Compilación

### Compilación y Ejecución desde Consola
1. Abre tu terminal en el directorio `PL_ProgAvanzada/PL/`.
2. Compila todos los archivos fuente de Java:
   ```bash
   javac -d bin src/com/karimysergio/pl1/*.java src/com/karimysergio/cliente/*.java
   ```
3. **Ejecutar el Servidor e Interfaz Principal (GUI de la simulación):**
   ```bash
   java -cp bin com.karimysergio.pl1.Main
   ```
4. **Ejecutar el Cliente de Monitorización Remota (GUI del cliente):**
   Abre una nueva terminal en el mismo equipo o en otro equipo de la red y ejecuta:
   ```bash
   java -cp bin com.karimysergio.cliente.ClienteRemotoGUI
   ```
   *(Asegúrate de que el cliente tiene conectividad al puerto 5000 del servidor).*
