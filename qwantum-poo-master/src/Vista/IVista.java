package Vista;

import Controlador.Controlador;
import Modelo.Dados.CaraDado;
import Modelo.Jugador.RankingHistoricoJugador;

import java.rmi.RemoteException;
import java.util.List;

public interface IVista {

    void setControlador(Controlador controlador);
    void setNombreJugador(String nombreJugador);

    // Mensajes genericos
    void mostrarMensaje(String msg);

    // Eventos del turno
    void miTurno(int ronda);

    void turnoDeOtroJugador(String nombreJugador, int ronda);

    void actualizarDados(int[][] tirada);

    void actualizarResultadosXColor(int[][] arr);

    // Acciones del jugador
    void pedirAccionJugador();

    void ofertaDeRestos();

    // Tablas individuales
    void actualizarMiTabla(Object tablas);

    // Errores y reintentos
    void colorInvalido();

    // Turnos y fin de partida
    void finDeTurno(int ronda);

    void mostrarResultadosFinales(String[] nombres, int[] puntos, int[] faltas, int[] puntajesFinales);

    void mostrarMenuInicial(int idJugador, Controlador controlador);

    void ColorTomado(String nombre, int color, int valor);

    void comenzarPartida();

    void mostrarRanking(List<RankingHistoricoJugador> ranking);

    void menuFinalizarPartida() ;

    void mostrarPartidasGuardadas(String[] partidas);

    void volverAlMenuPrincipal();

    void setRonda(int ronda);

    void setTiradorRonda(String nombre);

    void setTurnoActual(String nombre);

}