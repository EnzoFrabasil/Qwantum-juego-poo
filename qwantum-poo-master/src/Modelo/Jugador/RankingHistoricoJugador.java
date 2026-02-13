package Modelo.Jugador;

import java.io.Serializable;

public class RankingHistoricoJugador implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombreJugador;
    private int puntosAcumulados;

    public RankingHistoricoJugador(String nombre, int puntos) {
        this.nombreJugador = nombre;
        this.puntosAcumulados = puntos;
    }

    public String getNombreJugador() { return nombreJugador; }
    public int getPuntosAcumulados() { return puntosAcumulados; }

    public void sumarPuntos(int puntos) {
        this.puntosAcumulados += puntos;
    }
}

