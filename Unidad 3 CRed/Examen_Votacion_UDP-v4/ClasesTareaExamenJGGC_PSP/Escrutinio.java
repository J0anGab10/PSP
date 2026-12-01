package org.example;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * @author Juan Gabriel Galarza Claros
 */
public class Escrutinio {

    // Guardamos los votos de cada mesa y las mesas que ya estan cerradas
    private final Map<String, Map<String, Integer>> votosPorMesa = new HashMap<>();
    private final Set<String> mesasCerradas = new HashSet<>();

    // Este metodo guarda un voto en una mesa si todavia sigue abierta
    public synchronized boolean registrarVoto(String mesa, String candidatura) {
        // Comprobamos si la mesa ya esta cerrada
        if (mesasCerradas.contains(mesa)) {
            return false;
        }

        // Miramos si la mesa ya tiene votos guardados y si no la creamos
        Map<String, Integer> votosMesa = votosPorMesa.get(mesa);
        if (votosMesa == null) {
            votosMesa = new TreeMap<>();
            votosPorMesa.put(mesa, votosMesa);
        }

        // Sumamos 1 voto a esa candidatura
        int votosActuales = votosMesa.getOrDefault(candidatura, 0);
        votosMesa.put(candidatura, votosActuales + 1);
        return true;
    }

    // Este metodo cierra la mesa y devuelve los votos que tenia
    public synchronized Map<String, Integer> cerrarMesa(String mesa) {
        // Si ya estaba cerrada devolvemos null para avisar del error
        if (mesasCerradas.contains(mesa)) {
            return null;
        }

        mesasCerradas.add(mesa);

        // Si se cierra sin votos devolvemos el mapa vacio
        Map<String, Integer> votosMesa = votosPorMesa.get(mesa);
        if (votosMesa == null) {
            return new TreeMap<>();
        }
        return new TreeMap<>(votosMesa);
    }

    // Este metodo suma los votos de todas las mesas y devuelve el total
    public synchronized Map<String, Integer> getEscrutinioGlobal() {
        Map<String, Integer> total = new TreeMap<>();
        for (Map<String, Integer> votosMesa : votosPorMesa.values()) {
            for (Map.Entry<String, Integer> entrada : votosMesa.entrySet()) {
                String partido = entrada.getKey();
                int votos = entrada.getValue();
                total.put(partido, total.getOrDefault(partido, 0) + votos);
            }
        }
        return total;
    }
}
