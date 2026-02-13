package Controlador;

import Modelo.IModeloJuego;
import Modelo.Jugador.RankingHistoricoJugador;
import Vista.IVista;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.List;

public class Controlador implements IControladorRemoto {

    private IModeloJuego modelo;
    private IVista vista;
    private int miJugadorId = -1;//cada instancia del controlador representa un jugador
    private boolean enPartida = false;

    public Controlador(IVista vista) {
        this.vista = vista;
    } //asocia el controlador con su vista

    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) {
        this.modelo = (IModeloJuego) modeloRemoto;
    } //asocia el controlador con su modelo remoto

    public void unirAlJuego(String nombreJugador) {
        try {
            //devuelve el id del jugador y lo asignamos al controlador para saber que llamadas son para el
            this.miJugadorId = modelo.agregarJugador(nombreJugador);
            vista.mostrarMensaje(nombreJugador + " Conectado correctamente.");
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al unirse al juego: " + e.getMessage());
        }
    }

    public int getMiJugadorId() {
        return miJugadorId;
    }

    //ACCIONES DEL JUGADOR (ui -> modelo)
    public void jugadorActualInsertaColor(int color) {
        try {
            modelo.intentarInsertarColorTurnoActual(color);
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al insertar color: " + e.getMessage());
        }
    } //accion durante el turno del jugador, el jugador que es el tirador puede intentar insertar un color

    public void jugadorActualPasa() {
        try {
            modelo.pasaTurnoActual();
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al pasar turno: " + e.getMessage());
        }
    }//accion durante el turno del jugador, el jugador que es el tirador puede pasar su turno

    public void jugadorSecundarioInsertaColor(int color) {
        try {
            modelo.intentarTomarColorRestante(miJugadorId, color);
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error en la oferta de restos: " + e.getMessage());
        }
    } //accion durante la oferta de restos, el jugador que no es el tirador puede intentar tomar un color restante

    public void jugadorSecundarioPasa() {
        try {
            modelo.pasarOfertaRestos(miJugadorId);
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al pasar: " + e.getMessage());
        }
    }//accion durante la oferta de restos

    public void reintentarColor(int color) {
        try {
            modelo.reintentarColor(miJugadorId, color);
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al reintentar color: " + e.getMessage());
        }
    }

    public void saltar() {
        try {
            modelo.saltar(miJugadorId);
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al saltar: " + e.getMessage());
        }
    }
    //LOBBY Y PERSISTENCIA
    public void crearPartida(int cant) {
        try {
            boolean ok = modelo.crearPartida(miJugadorId, cant);

            if (!ok) {
                vista.mostrarMensaje("No se puede crear partida (ya existe o cantidad invalida).");
                vista.volverAlMenuPrincipal();
                return;
            }

            vista.mostrarMensaje("Partida creada. Esperando jugadores...");

        } catch (RemoteException e) {
            vista.mostrarMensaje("Error: " + e.getMessage());
            vista.volverAlMenuPrincipal();
        }
    } //Crea partida/lobby en el servidor, si falla vuelve al menu

    public void unirseAPartida(int idJugador) {
        try {
            boolean ok = modelo.unirseAPartida(idJugador);
            if (!ok) {
                vista.mostrarMensaje("Partida en curso o no existe.");
                vista.mostrarMenuInicial(idJugador, this);
            }
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al unirse a la partida.");
            vista.mostrarMenuInicial(idJugador, this);
        }
    } //Intenta unirse a un lobby/partida. Si no puede, vuelve a menu

    public void guardarPartida(String nombre) {
        try {
            boolean ok = modelo.guardarPartida(nombre);
            if (ok)
                vista.mostrarMensaje("Partida guardada correctamente.");
            else
                vista.mostrarMensaje("No se pudo guardar la partida.");
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error de conexion con el servidor.");
            e.printStackTrace();
        }
    }//Intenta guardar la partida actual en el servidor con un nombre

    public void solicitarPartidasGuardadas() {
        try {
            vista.mostrarPartidasGuardadas(modelo.obtenerPartidasGuardadas());
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al obtener partidas guardadas.");
        }
    } //pide listado de partidas guardadas al modelo

    public void verRanking() {
        try {
            modelo.solicitarRankingHistorico(miJugadorId);
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error de conexion con el servidor.");
        }
    } //pide ranking historico

    public void cargarPartidaPorIndice(int indice) {
        try {
            boolean ok = modelo.cargarPartidaPorIndice(indice);

            if (ok)
                vista.mostrarMensaje("Partida cargada. Podes unirte cuando quieras.");
            else
                vista.mostrarMensaje("No se pudo cargar la partida.");

        } catch (RemoteException e) {
            vista.mostrarMensaje("Error de conexion con el servidor.");
        }
    } //pide al servidor cargar una partid guardad pro indice

    public void finalizarPartida() {
        try {
            modelo.finalizarPartidaForzada();
        } catch (RemoteException e) {
            vista.mostrarMensaje("Error al finalizar la partida.");
        }
    } //solicita terminar/abortar una partida forzadamente en el servidor

    //MANEJO DE EVENTOS DEL MODELO
    @Override
    public void actualizar(IObservableRemoto origen, Object paquete) throws RemoteException {

        Object[] datos = (Object[]) paquete;
        String evento = (String) datos[0];

        if (!enPartida) {

            if (!evento.equals("partidaCreada")
                    && !evento.equals("jugadorUnido")
                    && !evento.equals("onRankingHistorico")
                    && !evento.equals("onPartidaIniciada")) {
                return;
            }
        }
        switch (evento) {

            case "onComienzoTurno" -> {

                if (!enPartida) return;

                int idTirador = (int) datos[1];
                String nombreTirador = (String) datos[2];
                int ronda = (int) datos[3];

                //actualizar panel de estado para TODOS
                vista.setRonda(ronda);
                vista.setTiradorRonda(nombreTirador);
                vista.setTurnoActual(nombreTirador); // al inicio, decide el tirador

                if (idTirador == miJugadorId)
                    vista.miTurno(ronda);
                else
                    vista.turnoDeOtroJugador(nombreTirador, ronda);
            }
            case "actualizarDados" -> {
                vista.actualizarDados((int[][]) datos[1]);
            }
            case "actualizarResultadosXColor" -> {
                vista.actualizarResultadosXColor((int[][]) datos[1]);
            }
            case "onAccionRequeridaJugadorActual" -> {
                int idJugador = (int) datos[1];
                if (idJugador == miJugadorId) {
                    vista.pedirAccionJugador();
                }
            }
            case "actualizarTablasJugador" -> {
                int idJugador = (int) datos[1];
                if (idJugador == miJugadorId)
                    vista.actualizarMiTabla(datos[2]);
            }
            case "onColorInvalido" -> {
                int idJugador = (int) datos[1];
                if (idJugador == miJugadorId)
                    vista.colorInvalido();
            }
            case "onColorTomado" -> {
                int idJugador = (int) datos[1];
                int color = (int) datos[2];
                int valor = (int) datos[3];

                String nombre = modelo.obtenerNombreJugador(idJugador);
                vista.ColorTomado(nombre, color, valor);
            }
            case "onOfertaRestosA" -> {
                int idJugador = (int) datos[1];

                // actualizar Turno interno para TODOS
                String nombre = modelo.obtenerNombreJugador(idJugador);
                vista.setTurnoActual(nombre);

                // solo el que debe decidir habilita botones
                if (idJugador == miJugadorId)
                    vista.ofertaDeRestos();
            }
            case "onFinTurno" -> {
                int ronda = (int) datos[1];
                vista.finDeTurno(ronda);
            }
            case "partidaCreada" -> {
                vista.mostrarMensaje("Partida creada. Cupo: " + datos[1]);
            }
            case "jugadorUnido" -> {
                int idJugador = (int) datos[1];
                String nombre = (String) datos[2];

                if (idJugador == miJugadorId) {
                    vista.setNombreJugador(nombre);
                }

                vista.mostrarMensaje(nombre + " se unio al lobby.");
            }
            case "onPartidaFinalizada" -> {
                enPartida = false;

                Object[] resultado = (Object[]) datos[1];
                vista.mostrarResultadosFinales(
                        (String[]) resultado[0],
                        (int[]) resultado[1],
                        (int[]) resultado[2],
                        (int[]) resultado[3]
                );
            }
            case "onRankingHistorico" -> {
                int idJugador = (int) datos[1];

                if (idJugador == miJugadorId) {
                    @SuppressWarnings("unchecked")
                    List<RankingHistoricoJugador> ranking =
                            (List<RankingHistoricoJugador>) datos[2];

                    vista.mostrarRanking(ranking);
                }
            }
            case "onPartidaGuardada" -> {
                int id = (int) datos[1];
                vista.mostrarMensaje("Partida guardada con ID: " + id);
            }
            case "onPartidaCargada" -> {
                // Obtener el ID del jugador actual del modelo
                int idJugador = modelo.obtenerIdsDeJugadores().get(0);
                String nombre = modelo.obtenerNombreJugador(idJugador);

                vista.setNombreJugador(nombre);
                vista.mostrarMensaje("Partida cargada como: " + nombre);
            }
            case "onPartidaAbortada" -> {
                enPartida = false;
                vista.mostrarMensaje("La partida fue finalizada por un jugador.");
                vista.volverAlMenuPrincipal();
            }
            case "onPartidaIniciada" -> {

                @SuppressWarnings("unchecked")
                List<Integer> ids = (List<Integer>) datos[1];

                if (ids.contains(miJugadorId)) {
                    enPartida = true;
                    vista.comenzarPartida();
                }
                return;
            }
            default -> vista.mostrarMensaje("Evento desconocido: " + evento);
        }
    }
}




