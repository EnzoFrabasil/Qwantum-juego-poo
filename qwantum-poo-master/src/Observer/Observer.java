package Observer;

import Modelo.Dados.CaraDado;
import Modelo.ResultadoPartida;

import java.util.List;

public interface Observer {

    // DATOS CRUDOS
    default void actualizarDados(CaraDado[] tirada) {}
    default void actualizarResultadosXColor(CaraDado[] resultados) {}
    default void actualizarTablasJugador(int idJugador, List<int[]> tablas) {}

    // EVENTOS DEL MODELO
    default void onComienzoTurno(int idJugador, int ronda) {}
    default void onAccionRequeridaJugadorActual(int idJugador) {}
    default void onOfertaRestosA(int idJugador, CaraDado[] puntosRestantes) {}
    default void onColorTomado(int idJugador, int colorOrdinal, int valor) {}
    default void onFinTurno(int ronda) {}
    default void onPartidaFinalizada(ResultadoPartida resultado) {}
    default void onColorInvalido(int idJugador) {}

}


