package Modelo.Tablas;

import java.io.Serializable;

public abstract class Tabla implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int[] tabla;

    public Tabla(int tamanio) {
        tabla = new int[tamanio];
    }

    public int[] getTabla() {
        return this.tabla.clone();
    }

    public boolean tablaLLena() {
        return tabla[tabla.length - 1] != 0;
    }

    // copia real del array interno
    public void copiarDesde(Tabla otra) {
        if (otra == null) return;

        if (otra.tabla == null) {
            this.tabla = new int[0];
            return;
        }

        if (this.tabla == null || this.tabla.length != otra.tabla.length) {
            this.tabla = new int[otra.tabla.length];
        }

        System.arraycopy(otra.tabla, 0, this.tabla, 0, otra.tabla.length);
    }
}
