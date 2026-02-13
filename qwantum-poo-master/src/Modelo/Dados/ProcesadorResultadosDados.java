package Modelo.Dados;

import Modelo.Util.Color;

public class ProcesadorResultadosDados  {
    //toma la tirada del tirador y la transforma en “totales por color”.
    private TiradorDeDados tiradorDeDados = new TiradorDeDados();
    private CaraDado[] resultadosXColor; // guarda los resultados

    public ProcesadorResultadosDados(TiradorDeDados tiradorDeDados) {
        this.tiradorDeDados = tiradorDeDados;
    }

    // procesa los resultados y notifica a los observadores
    public void procesarResultadosDados() {
        //arreglo de elementos inicializados en 0
        resultadosXColor = new CaraDado[Color.cantidadColores()];
        for (int i = 0; i < resultadosXColor.length; i++) {
            resultadosXColor[i] = new CaraDado(0, Color.getColorPorNumero(i));
        }
        for (CaraDado caraDado : tiradorDeDados.getResultadoDados()) {
            int valor = caraDado.getValor();

            if (caraDado.getColor() == Color.BLANCO) {
                // Si el color es blanco lo suma en todas las posiciones
                for (CaraDado resultado : resultadosXColor) {
                    resultado.setValor(resultado.getValor() + valor);
                }
            } else {
                // suma a los colores correspondientes
                int i = caraDado.getColorOrdinal();
                resultadosXColor[i].setValor(resultadosXColor[i].getValor() + valor);
            }
        }

    }

    // reinicia los resultados de un color a 0 (alguien los utilizo)
    public void reiniciarColor(Color color) {
        resultadosXColor[color.ordinal()].setValor(0);
        //metodo q viene el enum
    }

    public void reset() {
        this.resultadosXColor = null;
    }

    //devuelve el cara dado correspondiente de un color especefico
    public CaraDado getCaraDado(Color color) {
        for (CaraDado caraDado : resultadosXColor) {
            if (caraDado.getColor().equals(color)) {
                return caraDado; // si el color coincide devuelve
            }
        }
        return null;
    }

    //devuelve los valores de cada color en orden
    //VIOLETA, AZUL, ROJO, AMARILLO, BLANCO;
    //0,1,2,3,4

    //datos seguros para enviar al cliente
    public int[][] getTablaColorValor() {
        int[][] tabla = new int[resultadosXColor.length][2];

        for (int i = 0; i < resultadosXColor.length; i++) {
            tabla[i][0] = resultadosXColor[i].getColorOrdinal(); // color
            tabla[i][1] = resultadosXColor[i].getValor();        // valor
        }
        return tabla;
    }
}
