package Persistencia;

import Modelo.Tablas.TablaGeneral;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PartidaPersistida implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String nombrePartida;
    private final String fechaHoraCreacion;
    private final int rondaActual;

    // SIEMPRE 4 slots
    private final String[] nombres = new String[4];
    private final TablaGeneral[] tablas = new TablaGeneral[4];

    private final int indiceJugadorActual;
    private final int[][] resultadosXColor;

    public PartidaPersistida(
            int id,
            String nombrePartida,
            int rondaActual,
            String[] nombres,
            TablaGeneral[] tablas,
            int indiceJugadorActual,
            int[][] resultadosXColor
    ) {
        this.id = id;
        this.nombrePartida = nombrePartida;
        this.fechaHoraCreacion = generarFecha();
        this.rondaActual = rondaActual;
        this.indiceJugadorActual = indiceJugadorActual;
        this.resultadosXColor = resultadosXColor;

        //copia
        int cant = Math.min(4, nombres.length);
        System.arraycopy(nombres, 0, this.nombres, 0, cant);

        cant = Math.min(4, tablas.length);
        System.arraycopy(tablas, 0, this.tablas, 0, cant);
    }

    private String generarFecha() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }//devuelve la fecha hora actual como string

    // getters
    public String[] getNombres() { return nombres; }
    public TablaGeneral[] getTablas() { return tablas; }
    public int getIndiceJugadorActual() { return indiceJugadorActual; }
    public int getRondaActual() { return rondaActual; }
    public int[][] getResultadosXColor() { return resultadosXColor; }
    public String getNombre() { return nombrePartida; }
    public int getid() { return id; }

    public int getCantidadJugadores() {
        int count = 0;
        for (String nombre : nombres) {
            if (nombre != null) count++;
        }
        return count;
    }
}


