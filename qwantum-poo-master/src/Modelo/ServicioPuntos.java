package Modelo;

import Modelo.Dados.ProcesadorResultadosDados;
import Modelo.Jugador.Jugador;
import Modelo.Dados.CaraDado;
import Modelo.Util.Color;

public class ServicioPuntos {

    private final ProcesadorResultadosDados procesador;

    public ServicioPuntos(ProcesadorResultadosDados procesador) {
        this.procesador = procesador;
    }

    // Jugador actual paso su turno se le suma una falta
    public void procesarPasoDeTurno(Jugador actual) {
        actual.getTablaJugador().setFalta();
        actual.setSaltoturno();
    }

    //  VALIDACIONES
    public boolean esColorValido(Color c) {
        CaraDado cara = procesador.getCaraDado(c);
        return cara != null && cara.getValor() > 0;
    }

    //intenta insertar un color para un jugador
    //devuelve true si pudo insertarlo
    public boolean intentarInsertarColor(Jugador jugador, Color color) {

        // Validar disponibilidad del color
        CaraDado cara = procesador.getCaraDado(color);
        if (cara == null || cara.getValor() == 0)
            return false;

        // Insertar en tabla del jugador
        boolean ok = jugador.getTablaJugador().setPunto(cara);
        if (!ok) return false;

        // reiniciar ese color en el procesador
        procesador.reiniciarColor(color);

        // resetear contador de saltos del jugador
        jugador.resetTurnosSalteados();

        return true;
    }

    public int tomarColor(Jugador jugador, Color color) {

        CaraDado cara = procesador.getCaraDado(color);

        // si el color no esta disponible
        if (cara == null || cara.getValor() == 0)
            return -1;

        int valorOriginal = cara.getValor();

        // Intentar insertar en la tabla del jugador
        boolean insertado = jugador.getTablaJugador().setPunto(cara);

        if (!insertado)
            return -1; // no pudo tomarlo

        // reiniciar color en el procesador, para que nadie mas lo tome
        procesador.reiniciarColor(color);

        // resetear faltas
        jugador.resetTurnosSalteados();

        return valorOriginal;
    }

}
