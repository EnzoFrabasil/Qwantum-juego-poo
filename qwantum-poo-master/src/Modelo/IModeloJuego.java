package Modelo;

import Modelo.Jugador.Jugador;
import Modelo.Util.EstadoLobby;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public interface IModeloJuego extends IObservableRemoto {

    void iniciarPartida() throws RemoteException;

    void intentarInsertarColorTurnoActual(int color) throws RemoteException;

    void pasaTurnoActual() throws RemoteException;

    void intentarTomarColorRestante(int idJugador, int color) throws RemoteException;

    void pasarOfertaRestos(int idJugador) throws RemoteException;

    void reintentarColor(int idJugador, int color) throws RemoteException;

    void saltar(int idJugador) throws RemoteException;

    List<Integer> obtenerIdsDeJugadores() throws RemoteException;

    String obtenerNombreJugador(int idJugador) throws RemoteException;

    int agregarJugador(String nombre) throws RemoteException;

    boolean crearPartida(int idCreador, int cantidad) throws RemoteException;

    boolean unirseAPartida(int idJugador) throws RemoteException;

    boolean guardarPartida(String nombre)throws RemoteException;

    void solicitarRankingHistorico(int idJugador) throws RemoteException;

    void finalizarPartidaForzada() throws RemoteException;

    String[] obtenerPartidasGuardadas() throws RemoteException;

    boolean cargarPartidaPorIndice(int indice) throws RemoteException;
}
