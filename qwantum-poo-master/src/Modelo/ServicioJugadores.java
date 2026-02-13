package Modelo;

import Modelo.Jugador.Jugador;
import java.util.ArrayList;
import java.util.List;

public class ServicioJugadores {

    private List<Jugador> jugadores = new ArrayList<>();

    public Jugador agregarJugador(String nombre) {
        Jugador nuevo = new Jugador(nombre);
        jugadores.add(nuevo);
        return nuevo;
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public Jugador getJugadorPorId(int id) {
        for (Jugador j : jugadores) {
            if (j.getid() == id) return j;
        }
        return null;
    }
}

