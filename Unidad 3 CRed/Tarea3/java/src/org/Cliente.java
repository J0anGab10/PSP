package org;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {

        int puerto = 12345;

        try (DatagramSocket socketCliente = new DatagramSocket();
             Scanner teclado = new Scanner(System.in)) {

            socketCliente.setSoTimeout(3000); // Espera máximo 3 segundos si el servidor no responde
            InetAddress destino = InetAddress.getByName("127.0.0.1");
            String mensaje = "";

            while (!mensaje.equals("@salir@")) {
                System.out.println();
                System.out.println("1. Consultar un sensor");
                System.out.println("2. Listado de sensores");
                System.out.println("3. Ayuda");
                System.out.println("4. Salir");
                System.out.print("Opcion: ");
                String opcion = teclado.nextLine();

                if (opcion.equals("1")) {
                    System.out.print("Nombre del sensor (temperatura, humedad, viento): ");
                    String nombre = teclado.nextLine();
                    mensaje = "@sensor#" + nombre + "@";
                } else if (opcion.equals("2")) {
                    mensaje = "@listadoSensores@";
                } else if (opcion.equals("3")) {
                    mensaje = "@ayuda@";
                } else if (opcion.equals("4")) {
                    mensaje = "@salir@";
                } else {
                    System.out.println("Opción no válida. Inténtalo de nuevo.");
                    continue;
                }

                byte[] datos = mensaje.getBytes();
                DatagramPacket paqueteEnvio = new DatagramPacket(datos, datos.length, destino, puerto);
                socketCliente.send(paqueteEnvio);

                try {
                    byte[] buffer = new byte[1024];
                    DatagramPacket paqueteRespuesta = new DatagramPacket(buffer, buffer.length);
                    socketCliente.receive(paqueteRespuesta);

                    String respuesta = new String(paqueteRespuesta.getData(), 0, paqueteRespuesta.getLength());
                    System.out.println("Servidor responde: " + respuesta);
                } catch (SocketTimeoutException e) {
                    System.out.println("ERROR: Tiempo de espera agotado. El servidor no responde.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error en el cliente: " + e.getMessage());
        }
    }
}