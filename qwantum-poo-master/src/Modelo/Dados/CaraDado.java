package Modelo.Dados;

import Modelo.Util.Color;

import java.io.Serializable;

//VIOLETA, AZUL, ROJO, AMARILLO, BLANCO;
//0,1,2,3,4
public class CaraDado implements Serializable {
    private int valor;
    private Color color;

    public CaraDado(int valor, Color color) {
        this.valor = valor;
        this.color = color;
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        this.valor = valor;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
    // Metodo para obtener el color como int
    public int getColorOrdinal() {
        return color.ordinal(); // Devuelve el indice del color
    }

    @Override
    public String toString() {
        return valor +":"+color;
    }
}

