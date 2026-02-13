package Modelo;

import Modelo.Util.EstadoLobby;
import java.util.ArrayList;
import java.util.List;

public class ServicioLobby {

    private EstadoLobby estado = EstadoLobby.SIN_PARTIDA;
    private int jugadoresEsperados = 0;
    private final List<Integer> jugadoresEnLobby = new ArrayList<>();

    // estado

    public boolean hayLobby() {
        return estado != EstadoLobby.SIN_PARTIDA;
    }

    public boolean estaListo() {
        return estado == EstadoLobby.PARTIDA_LISTA;
    }

    public List<Integer> getJugadoresEnLobby() {
        return new ArrayList<>(jugadoresEnLobby);
    }

    // crear lobby
    public boolean crearLobby(int idCreador, int cantidad) {

        if (estado != EstadoLobby.SIN_PARTIDA) return false;
        if (cantidad < 2 || cantidad > 4) return false;

        jugadoresEnLobby.clear();

        //solo si es un jugador real sino es una partida cargada y no se lo agrega
        if (idCreador >= 0) jugadoresEnLobby.add(idCreador); //

        jugadoresEsperados = cantidad;
        estado = EstadoLobby.PARTIDA_CREADA;
        return true;
    }

    public boolean puedeUnirse(int idJugador) {
        if (estado == EstadoLobby.SIN_PARTIDA)
            return false;

        if (estado == EstadoLobby.PARTIDA_LISTA)
            return false;

        if (jugadoresEnLobby.size() >= jugadoresEsperados)
            return false;

        return true;
    }

    public boolean yaEstaEnLobby(int idJugador) {
        return jugadoresEnLobby.contains(idJugador);
    }//devuelve true si se encuentra en la lista (metodo de java)

    public boolean unirJugador(int idJugador) {

        if (!puedeUnirse(idJugador))
            return false;

        if (yaEstaEnLobby(idJugador))
            return true;

        jugadoresEnLobby.add(idJugador);

        if (jugadoresEnLobby.size() == jugadoresEsperados) {
            estado = EstadoLobby.PARTIDA_LISTA;
        }

        return true;
    }

    public void reset() {
        estado = EstadoLobby.SIN_PARTIDA;
        jugadoresEsperados = 0;
        jugadoresEnLobby.clear();
    }

}

