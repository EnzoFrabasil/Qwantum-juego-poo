package Modelo;

import Modelo.Jugador.Jugador;

import java.util.List;

public class ServicioEstadoJuego {

    private ResultadoPartida resultado = new ResultadoPartida();

    public boolean esFinDePartida(List<Jugador> jugadores) {
        //recorre todos los jugadores y si cualquiera cumple alguna condicion, termina la partida
        for (Jugador j : jugadores) {

            if (j.getTablaJugador().tablaResultadosLlena()) return true;
            if (j.getTablaJugador().tablaFaltasLlena()) return true;
            if (j.getTurnosSalteados() > 1) return true;
        }

        return false;
    }

    public boolean esFinDeTurno(List<Jugador> jugadores) {
        return esFinDePartida(jugadores);
    }

    public void calcularResultadosFinales(List<Jugador> jugadores) {
        resultado.obtenerResultadosDeJugadores(jugadores);
    } // no calcula puntos, solo pide que arme el ranking

    public void reset() {
        resultado = new ResultadoPartida();
    }

    public ResultadoPartida getResultadoFinal() {
        return resultado;
    }
}


