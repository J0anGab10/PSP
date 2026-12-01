package org.example;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 * @author Juan Gabriel Galarza Claros
 */
public class ServidorUDP {

    // Puerto donde escucha el servidor y tamaño del buffer
    private static final int PUERTO = 12345;
    private static final int TAMAÑO_BUFFER = 1024;

    public static void main(String[] args) {
        // Creamos un unico escrutinio para compartirlo entre todos los hilos
        Escrutinio escrutinio = new Escrutinio();

        System.out.println("Servidor de recuento UDP iniciado en el puerto " + PUERTO);

        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            while (true) {
                // Preparamos un paquete vacio para recibir lo que mande el cliente
                byte[] buffer = new byte[TAMAÑO_BUFFER];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                socket.receive(paquete);

                // Lanzamos un hilo nuevo para atender este paquete
                Thread hilo = new Thread(new ManejadorMensaje(socket, paquete, escrutinio));
                hilo.start();
            }
        } catch (IOException ex) {
            System.err.println("Error en el servidor: " + ex.getMessage());
        }
    }
}
