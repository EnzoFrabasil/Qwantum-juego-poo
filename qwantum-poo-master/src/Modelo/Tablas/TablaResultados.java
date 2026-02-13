package Modelo.Tablas;

import java.util.Arrays;

public class TablaResultados extends Tabla{
    private int[] tablaResultados;

    public TablaResultados() {
        super(6);
        this.tablaResultados = new int[6];
    }

    public void calcularResultado(TablaPuntos[] tablaPuntos) {

        // Reiniciar tabla
        for (int i = 0; i < tablaResultados.length; i++) {
            tablaResultados[i] = 0;
        }

        int colores = tablaPuntos.length;

        // Cantidad de filas por tabla
        int filas = tablaPuntos[0].getTabla().length;

        for (int col = 0; col < filas; col++) {

            int[] valores = new int[colores];

            // Cargar valores de la columna col
            for (int c = 0; c < colores; c++) {
                valores[c] = tablaPuntos[c].getTabla()[col];
            }

            // Si alguno es 0, la columna no esta completa
            boolean incompleta = false;
            for (int v : valores) {
                if (v == 0) {
                    incompleta = true;
                    break;
                }
            }

            if (incompleta) {
                tablaResultados[col] = 0;
                continue;
            }

            // Ordenar valores
            Arrays.sort(valores);

            // El segundo mas bajo es el indice 1
            tablaResultados[col] = valores[1];
        }
    }

    public int[] getTabla() {
        return tablaResultados;
    }

    public int getSumaTotal() {
        //recorre toda la tabla y suma
        int suma = 0;
        for (int i = 0; i < tablaResultados.length; i++) {
            suma += tablaResultados[i];
        }
        return suma;
    }

    @Override
    public boolean tablaLLena() {
        // recorre toda la tabla y verifica si alguna posicion es igual a 0
        for (int i = 0; i < tablaResultados.length; i++) {
            if (tablaResultados[i] == 0) {
                return false;  // si se encuentra un 0, la tabla no esta llena
            }
        }
        return true;
    }
    //COPIA EL CONTENIDO DEL ARREGLO TABLA DE OTRO OBJETO TABLARESULTADOS DENTRO DEL ARREGLO DE ESTE OBJETO
    public void copiarDesde(TablaResultados otra) {
        if (otra == null) return;
        System.arraycopy(otra.tablaResultados, 0, this.tablaResultados, 0, this.tablaResultados.length);
    }
}

