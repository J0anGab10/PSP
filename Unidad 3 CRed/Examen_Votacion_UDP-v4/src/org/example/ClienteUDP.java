package org.example;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * @author Juan Gabriel Galarza Claros
 */
public class ClienteUDP {

    // Datos de conexion y tiempo maximo de espera
    private static final String HOST = "127.0.0.1";
    private static final int PUERTO_SERVIDOR = 12345;
    private static final int TAMANO_BUFFER = 1024;
    private static final int TIMEOUT_MS = 3000;

    public static void main(String[] args) {
        // Mensajes que vamos a enviar para simular dos mesas
        String[] mesa1 = {
                "@voto#mesa1#Pagua@",
                "@voto#mesa1#Tuego@",
                "@voto#mesa1#Pagua@",
                "@cierre#mesa1@"
        };
        String[] mesa2 = {
                "@voto#mesa2#Monterca@",
                "@voto#mesa2#Fayrie@",
                "@voto#mesa2#Tuego@",
                "@cierre#mesa2@"
        };
        String[] pedirResultados = { "@resultados@" };

        try (DatagramSocket socket = new DatagramSocket()) {
            // Ponemos un limite de tiempo por si el servidor no responde
            socket.setSoTimeout(TIMEOUT_MS);
            InetAddress servidor = InetAddress.getByName(HOST);

            System.out.println("--- MESA 1 ---");
            enviarMensajes(socket, servidor, mesa1);

            System.out.println("--- MESA 2 ---");
            enviarMensajes(socket, servidor, mesa2);

            System.out.println("--- RESULTADO GLOBAL ---");
            enviarMensajes(socket, servidor, pedirResultados);

        } catch (SocketTimeoutException ex) {
            System.err.println("Error: el servidor no responde a tiempo.");
        } catch (IOException ex) {
            System.err.println("Error de red: " + ex.getMessage());
        }
    }

    // Este metodo recorre los mensajes y los manda de uno en uno
    private static void enviarMensajes(DatagramSocket socket, InetAddress servidor, String[] mensajes)
            throws IOException {
        for (String mensaje : mensajes) {
            enviarYEsperar(socket, servidor, mensaje);
        }
    }

    // Este metodo envia un mensaje y espera la respuesta del servidor antes de seguir
    private static String enviarYEsperar(DatagramSocket socket, InetAddress servidor, String mensaje)
            throws IOException {
        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
        DatagramPacket envio = new DatagramPacket(datos, datos.length, servidor, PUERTO_SERVIDOR);
        System.out.println("Envio -> " + mensaje);
        socket.send(envio);

        // Esperamos a recibir la confirmacion del servidor
        byte[] buffer = new byte[TAMANO_BUFFER];
        DatagramPacket recibido = new DatagramPacket(buffer, buffer.length);
        socket.receive(recibido);

        String respuesta = new String(recibido.getData(), 0, recibido.getLength(), StandardCharsets.UTF_8);
        System.out.println("Respuesta -> " + respuesta);
        System.out.println();
        return respuesta;
    }
}
