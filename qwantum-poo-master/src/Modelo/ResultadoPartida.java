package Modelo;

import Modelo.Jugador.Jugador;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ResultadoPartida implements Serializable {

    private List<Object[]> ranking = new ArrayList<>();

    //RANKING FINAL DIRECTAMENTE DE JUGADORES
    public void obtenerResultadosDeJugadores(List<Jugador> jugadores) {

        ranking = new ArrayList<>();
        for (Jugador jugador : jugadores) {

            int[] resultados = jugador.getTablaJugador().obtenerResultadosFinales();
            Object[] fila = new Object[4];
            fila[0] = jugador.getNombre();
            fila[1] = resultados[0];   // puntos
            fila[2] = resultados[1];   // faltas
            fila[3] = resultados[2];   // puntaje final

            ranking.add(fila);
        }
        // ordenar por puntaje final DESC
        ranking.sort((a, b) -> Integer.compare((int)b[3], (int)a[3]));
    }

    private String[] getNombres() {
        String[] arr = new String[ranking.size()];
        for (int i = 0; i < ranking.size(); i++) {
            arr[i] = (String) ranking.get(i)[0];
        }
        return arr;
    }

    private int[] getPuntos() {
        int[] arr = new int[ranking.size()];
        for (int i = 0; i < ranking.size(); i++) {
            arr[i] = (int) ranking.get(i)[1];
        }
        return arr;
    }

    private int[] getFaltas() {
        int[] arr = new int[ranking.size()];
        for (int i = 0; i < ranking.size(); i++) {
            arr[i] = (int) ranking.get(i)[2];
        }
        return arr;
    }

    private int[] getPuntajesFinales() {
        int[] arr = new int[ranking.size()];
        for (int i = 0; i < ranking.size(); i++) {
            arr[i] = (int) ranking.get(i)[3];
        }
        return arr;
    }

    public Object[] getResultadoPartida() {

        String[] nombres = getNombres();
        int[] puntos = getPuntos();
        int[] faltas = getFaltas();
        int[] puntajesFinales = getPuntajesFinales();

        return new Object[] {
                nombres,
                puntos,
                faltas,
                puntajesFinales
        };
    }
}

