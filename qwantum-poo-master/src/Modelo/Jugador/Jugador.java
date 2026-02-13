package Modelo.Jugador;

import Modelo.Tablas.TablaGeneral;

import java.io.Serializable;


public class Jugador implements Serializable {

    private static int contadorIds = 0;

    private final int idJugador;
    private String nombre;

    private final TablaGeneral tabla;
    private int turnosSalteados = 0;

    public Jugador(String nombre) {
        this(nombre, new TablaGeneral());
    }

    public Jugador(String nombre, TablaGeneral tabla) {
        this.idJugador = ++contadorIds;
        this.nombre = nombre;
        this.tabla = tabla;
    }

    public TablaGeneral getTablaJugador(){ return this.tabla; }

    public void setSaltoturno() {
        turnosSalteados++;
    }

    public void resetTurnosSalteados() {
        turnosSalteados = 0;
    }

    public String getNombre() { return nombre; }

    public int getTurnosSalteados() { return turnosSalteados; }

    public int getid() { return this.idJugador;}

    public void setNombre(String nombrePersistido) {
        this.nombre = nombrePersistido;
    }
}