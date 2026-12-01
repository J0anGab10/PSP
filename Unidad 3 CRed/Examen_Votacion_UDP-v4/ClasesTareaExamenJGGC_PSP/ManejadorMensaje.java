package org.example;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Juan Gabriel Galarza Claros
 */
public class ManejadorMensaje implements Runnable {

    // Formatos que aceptamos en los mensajes
    private static final Pattern PATRON_VOTO = Pattern.compile("@voto#([^#@]+)#([^#@]+)@");
    private static final Pattern PATRON_CIERRE = Pattern.compile("@cierre#([^#@]+)@");
    private static final Pattern PATRON_RESULTADOS = Pattern.compile("@resultados@");

    // Necesitamos el socket para responder, el paquete recibido y el escrutinio compartido
    private final DatagramSocket socket;
    private final DatagramPacket paquete;
    private final Escrutinio escrutinio;

    public ManejadorMensaje(DatagramSocket socket, DatagramPacket paquete, Escrutinio escrutinio) {
        this.socket = socket;
        this.paquete = paquete;
        this.escrutinio = escrutinio;
    }

    @Override
    public void run() {
        // Pasamos los bytes del paquete a texto
        String mensaje = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();
        System.out.println("Mensaje recibido de " + paquete.getAddress() + ":" + paquete.getPort() + " -> " + mensaje);

        String respuesta = procesarMensaje(mensaje);

        System.out.println("Respuesta enviada: " + respuesta);
        enviarRespuesta(respuesta);
    }

    // Este metodo mira que tipo de mensaje nos llega y prepara la respuesta
    private String procesarMensaje(String mensaje) {
        Matcher matcherVoto = PATRON_VOTO.matcher(mensaje);
        // Comprobamos si el mensaje es un voto
        if (matcherVoto.matches()) {
            String mesa = matcherVoto.group(1);
            String candidatura = matcherVoto.group(2);
            // Intentamos registrar el voto si la mesa no esta cerrada
            if (escrutinio.registrarVoto(mesa, candidatura)) {
                return "Voto para " + candidatura + " en " + mesa + " registrado.";
            }
            return "ERROR: la " + mesa + " ya esta cerrada. No admite mas votos.";
        }

        Matcher matcherCierre = PATRON_CIERRE.matcher(mensaje);
        // Comprobamos si quieren cerrar una mesa
        if (matcherCierre.matches()) {
            String mesa = matcherCierre.group(1);
            Map<String, Integer> resultadoMesa = escrutinio.cerrarMesa(mesa);
            // Si devuelve null es porque esa mesa ya estaba cerrada
            if (resultadoMesa == null) {
                return "ERROR: la " + mesa + " ya estaba cerrada.";
            }
            return "ESCRUTINIO " + mesa + ": " + formatearResultados(resultadoMesa);
        }

        // Comprobamos si piden los resultados globales
        if (PATRON_RESULTADOS.matcher(mensaje).matches()) {
            return "RESULTADOS GLOBALES: " + formatearResultados(escrutinio.getEscrutinioGlobal());
        }

        // Si no coincide con nada devolvemos un mensaje de error
        return "ERROR: mensaje no valido '" + mensaje
                + "'. Formatos: @voto#mesa#candidatura@, @cierre#mesa@, @resultados@";
    }

    // Este metodo pasa el mapa de votos a texto para poder enviarlo
    private static String formatearResultados(Map<String, Integer> mapa) {
        // Si no hay ningun voto devolvemos este aviso
        if (mapa.isEmpty()) {
            return "(sin votos)";
        }
        StringBuilder texto = new StringBuilder();
        for (Map.Entry<String, Integer> entrada : mapa.entrySet()) {
            // Ponemos una coma si ya habiamos metido algun partido antes
            if (texto.length() > 0) {
                texto.append(", ");
            }
            texto.append(entrada.getKey()).append("=").append(entrada.getValue());
        }
        return texto.toString();
    }

    // Este metodo manda la respuesta a la IP y puerto del cliente
    private void enviarRespuesta(String texto) {
        byte[] datos = texto.getBytes(StandardCharsets.UTF_8);
        DatagramPacket respuesta = new DatagramPacket(datos, datos.length,
                paquete.getAddress(), paquete.getPort());
        try {
            socket.send(respuesta);
        } catch (IOException ex) {
            System.err.println("Error al enviar la respuesta: " + ex.getMessage());
        }
    }
}
