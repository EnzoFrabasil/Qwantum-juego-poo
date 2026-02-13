package Modelo.Tablas;

import Modelo.Dados.CaraDado;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TablaGeneral implements Serializable {

    private TablaResultados tablaResultados;
    private TablaFaltas tablaFaltas;
    private TablaPuntos [] tablaPuntos;
    private static final int COLORES = 4;

    public TablaGeneral(){
        this.tablaPuntos = new TablaPuntos[COLORES];
        this.tablaResultados = new TablaResultados();
        this.tablaFaltas = new TablaFaltas();

        // tabla de puntos para cada color.
        for (int i = 0; i < COLORES; i++) {
            this.tablaPuntos[i] = new TablaPuntos();
        }
    }

    public boolean setFalta() {
        return this.tablaFaltas.setFalta();
    }

    public boolean setPunto(CaraDado caraDado) {
        //intenta inserte el puntaje
        boolean resultado = tablaPuntos[caraDado.getColorOrdinal()].agregarPuntos(caraDado.getValor());
        if (resultado) { // si funciono notifico
            this.tablaResultados.calcularResultado(this.tablaPuntos);
        }
        return resultado;
    }

    //METODOS PARA CALCULAR RESULTADOS
    public int getResultadoFinal(){
       return this.tablaResultados.getSumaTotal() - this.tablaFaltas.calcularPenalizacion();
    }

    public boolean tablaResultadosLlena() {
        // Si la tabla de resultados no esta llena, no hace falta seguir
        if (!tablaResultados.tablaLLena()) {
            return false;
        }
        // Verificar que todas las tablas de puntos esten llenas
        for (int i = 0; i < COLORES; i++) {
            if (!tablaPuntos[i].tablaLLena()) {
                return false;
            }
        }

        return true;
    }

    public boolean tablaFaltasLlena(){
        return tablaFaltas.tablaLLena();
    }

    //devuelve todas las tablas del jugador, COPIA.
    public List<int[]> obtenerTodasLasTablas() {

        List<int[]> tablas = new ArrayList<>(COLORES + 2);

        // Tablas de puntos (una por color)
        for (int i = 0; i < COLORES; i++) {
            tablas.add(tablaPuntos[i].getTabla().clone());
        }

        // Tabla de resultados
        tablas.add(tablaResultados.getTabla().clone());

        // Tabla de faltas
        tablas.add(tablaFaltas.getTabla().clone());

        return tablas;
    }


    public int[] obtenerResultadosFinales() {

        int resultados = tablaResultados.getSumaTotal();
        int faltas = tablaFaltas.calcularPenalizacion();

        return new int[] {
                resultados,
                faltas,
                resultados - faltas
        };
    }

    public void copiarDesde(TablaGeneral otra) {

        if (otra == null) return;

        // Copiar tablas de puntos (4 colores)
        for (int i = 0; i < COLORES; i++) {
            this.tablaPuntos[i].copiarDesde(otra.tablaPuntos[i]);
        }

        // Copiar tabla de resultados
        this.tablaResultados.copiarDesde(otra.tablaResultados);

        // Copiar tabla de faltas
        this.tablaFaltas.copiarDesde(otra.tablaFaltas);
    }//copia datos en el objeto actual

    //COPIA EL CONTENIDO DEL ARREGLO TABLA DE OTRO OBJETO TABLAGENERAL DENTRO DEL ARREGLO DE ESTE OBJETO
    public TablaGeneral clonar() {
        TablaGeneral copia = new TablaGeneral();
        copia.copiarDesde(this);
        return copia;
    }// es una copia en un nuevo objeto para evitar que lo modifiquen desde afuera

    public void reset() {

        // reset tablas de puntos
        for (int i = 0; i < COLORES; i++) {
            this.tablaPuntos[i] = new TablaPuntos(); // recrea vacia
        }

        // reset resultados y faltas
        this.tablaResultados = new TablaResultados();
        this.tablaFaltas = new TablaFaltas();
    }
}
