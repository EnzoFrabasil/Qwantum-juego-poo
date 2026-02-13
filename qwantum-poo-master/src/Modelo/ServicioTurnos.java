package Modelo;

import Modelo.Jugador.Jugador;
import java.util.List;
public class ServicioTurnos {

    // EL JUGADOR ACTUAL ES EL TIRADOR DELA RONDA
    private Jugador jugadorActual; // tirador
    private int ronda = 1;

    // Oferta de restos (recorre NO tiradores)
    private int jugadorOferta = -1;
    private Jugador tiradorDeLaRonda = null;

    private int indiceJugadorActualCargado = 0;
    public void setIndiceJugadorActualCargado(int id){ this.indiceJugadorActualCargado = id; }
    public int getIndiceJugadorActualCargado(){ return indiceJugadorActualCargado; }

    //INICIALIZA LA TIRADOR
    public Jugador obtenerTiradorActual(List<Jugador> jugadores) {
        if (jugadores == null || jugadores.isEmpty())
            throw new IllegalArgumentException("Lista de jugadores vacia.");

        if (jugadorActual == null) {
            jugadorActual = jugadores.get(0); // toma al primer tirador
            ronda = 1;
        }
        return jugadorActual;
    }

    // avanza al siguiente tirador
    public Jugador avanzarTirador(List<Jugador> jugadores) {
        if (jugadores == null || jugadores.isEmpty())
            throw new IllegalArgumentException("Lista de jugadores vacia.");

        if (jugadorActual == null) {
            // si por algun motivo no estaba seteado lo inicializa
            jugadorActual = jugadores.get(0);
            ronda = 1;
            return jugadorActual;
        }

        int posActual = jugadores.indexOf(jugadorActual);
        if (posActual < 0) {
            jugadorActual = jugadores.get(0);
            ronda = 1;
            return jugadorActual;
        }

        int posSiguiente = (posActual + 1) % jugadores.size(); // lo hace con modulo para volver al inicio
        jugadorActual = jugadores.get(posSiguiente);

        // cada cambio de tirador implica una nueva ronda
        ronda++;

        return jugadorActual;
    }

    public Jugador getJugadorActual() {
        return jugadorActual;
    }

    public int getRonda() {
        return ronda;
    }

    //  OFERTA DE RESTOS
    //Comienza la oferta para los NO tiradores. arranca desde el siguiente al tirador, y termina cuando volveria al tirador.
    public void iniciarOferta(List<Jugador> jugadores) {
        if (jugadores == null || jugadores.isEmpty())
            throw new IllegalArgumentException("Lista de jugadores vacia.");

        if (jugadorActual == null) {
            jugadorActual = jugadores.get(0);
            ronda = 1;
        }

        this.tiradorDeLaRonda = jugadorActual; //guardo al tirador de la ronda para saber cuando termina la oferta

        int posTirador = jugadores.indexOf(tiradorDeLaRonda);
        if (posTirador < 0) {
            tiradorDeLaRonda = jugadores.get(0);
            jugadorActual = tiradorDeLaRonda;
            posTirador = 0;
        }

        // primer NO tirador
        this.jugadorOferta = (posTirador + 1) % jugadores.size();
    }

    // Devuelve el jugador al que le toca decidir en la oferta (NO tirador)
    public Jugador getJugadorOfertaActual(List<Jugador> jugadores) {
        if (jugadorOferta < 0)
            throw new IllegalStateException("Oferta no iniciada.");
        return jugadores.get(jugadorOferta);
    }

    // el siguiente es el tirador por lo cual no debe ofrecerla oferta.
    public boolean esFinOferta(List<Jugador> jugadores) {
        if (jugadorOferta < 0) return true;
        return jugadores.get(jugadorOferta).getid() == tiradorDeLaRonda.getid();
    }

    public void avanzarOferta(List<Jugador> jugadores) {
        if (jugadorOferta < 0)
            throw new IllegalStateException("Oferta no iniciada.");
        jugadorOferta = (jugadorOferta + 1) % jugadores.size();
    }

    public void setRonda(int ronda) {
        this.ronda = ronda;
    }

    public void setJugadorActual(Jugador jugador) {
        this.jugadorActual = jugador;
    }

    public void reset() {
        ronda = 1;
        jugadorActual = null;
        jugadorOferta = -1;
        tiradorDeLaRonda = null;
    }
}



