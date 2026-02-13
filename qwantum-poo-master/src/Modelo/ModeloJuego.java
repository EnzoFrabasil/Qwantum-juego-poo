package Modelo;
import Modelo.Dados.ProcesadorResultadosDados;
import Modelo.Dados.TiradorDeDados;
import Modelo.Jugador.Jugador;
import Modelo.Tablas.TablaGeneral;
import Modelo.Util.Color;
import Modelo.Util.EstadoPartida;
import Persistencia.PartidaPersistida;
import Persistencia.RankingHistorico;
import Persistencia.ServicioPersistencia;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;
import java.rmi.RemoteException;
import java.util.ArrayList;import java.util.List;

public class ModeloJuego extends ObservableRemoto implements IModeloJuego {
    //coordina servicios,mantiene el estado global del juego y notifica a las vistas
    private List<Jugador> jugadoresPartida = new ArrayList<>();//lista jugadores
    private EstadoPartida estado = EstadoPartida.INICIAL; //estado de la partida
    private int idPartidaActual = 0;
    //servicios
    private final ServicioJugadores servicioJugadores = new ServicioJugadores();
    private final ServicioTurnos servicioTurnos = new ServicioTurnos();
    private final ServicioEstadoJuego servicioEstado = new ServicioEstadoJuego();
    private final TiradorDeDados tirador = new TiradorDeDados();
    private final ProcesadorResultadosDados procesador;
    private final ServicioPuntos servicioPuntos;
    private final ServicioPersistencia servicioPersistencia = new ServicioPersistencia();
    private final ServicioLobby servicioLobby = new ServicioLobby();
    //estados para cargar una partida
    private String[] nombresCargados = null;
    private TablaGeneral[] tablasCargadas = null;
    private int cantCargados = 0;

    public ModeloJuego() {
        this.procesador = new ProcesadorResultadosDados(tirador);
        this.servicioPuntos = new ServicioPuntos(procesador);
    }

    private void notificar(Object... cosas) throws RemoteException {
        notificarObservadores(cosas);
    } //metodo para enviar eventos a los observadores. "canal de notificaciones"

    private void notificarTablasJugador(Jugador jugador) throws RemoteException {
        notificar(
                "actualizarTablasJugador",
                jugador.getid(),
                jugador.getTablaJugador().obtenerTodasLasTablas()
        );
    } //refresca la tabla del jugador pasado por parametro

    // INICIO DE PARTIDA Y FLUJO DE TURNOS.

    public void iniciarPartida() throws RemoteException {

        int cant = jugadoresPartida.size();
        if (cant < 2 || cant > 4) //valida
            throw new IllegalArgumentException("Cantidad invalida.");

        List<Integer> ids = new ArrayList<>();
        for (Jugador j : jugadoresPartida) {
            if (j == null)
                throw new IllegalStateException("Jugador null en jugadoresPartida");
            ids.add(j.getid());
        }
        notificar("onPartidaIniciada", ids); //notifica a los clientes que la partida ha comenzado, enviando la lista de ids de los jugadores

        for (Jugador j : jugadoresPartida) {
            notificarTablasJugador(j);
        } // notifica a cada jugador sus tablas iniciales (vacias)

        iniciarTurno();
    }

    private void iniciarTurno() throws RemoteException {
        if (esEstadoFinalizado()) return;

        estado = EstadoPartida.COMIENZO_TURNO;
        procesador.reset(); //cambio de turno limpia los resultados de dados anteriores
        Jugador actual = servicioTurnos.obtenerTiradorActual(jugadoresPartida);
        notificar("onComienzoTurno", actual.getid() ,actual.getNombre() , servicioTurnos.getRonda());
        tirador.tirarDados();
        notificar("actualizarDados", tirador.getResultadoDadosSeguro());
        procesador.procesarResultadosDados();
        notificar("actualizarResultadosXColor", procesador.getTablaColorValor());

        for (Jugador j : jugadoresPartida) {
            notificarTablasJugador(j);
        }

        estado = EstadoPartida.ESPERANDO_ACCION_JUGADOR_ACTUAL;
        notificar("onAccionRequeridaJugadorActual", actual.getid());
    } //define comienzo de turno,resetea procesador,obtiene tirador actual,procesa resultados x color,notifica a los jugadores y espera accion del jugador

    //ACCIONES DE LOS JUGADORES -(TOMAR COLOR / PASAR)

    public void intentarInsertarColorTurnoActual(int color) throws RemoteException  {
        if (esEstadoFinalizado()) return;
        if (!esEstadoTurnoActual()) return;

        Jugador actual = servicioTurnos.getJugadorActual();
        Color c = Color.getColorPorNumero(color - 1);

        if (!intentarTomarColor(actual, c)) return; //si fallo nunca cambia el estado ni avanza la oferta de restos

        iniciarOfertaRestos();
    }// Si es el turno del jugador actual, intenta tomar el color seleccionado. Si lo logra, inicia la oferta de restos a los otros jugadores.

    public void pasaTurnoActual() throws RemoteException  {

        if (!esEstadoTurnoActual()) return;
        Jugador actual = servicioTurnos.getJugadorActual();
        servicioPuntos.procesarPasoDeTurno(actual); //aplica falta
        notificarTablasJugador(actual); //notifica

        iniciarOfertaRestos();
    }//si el jugador TIRADOR decide pasar, se aplica penalizacion y se inicia la oferta de restos a los otros jugadores.

    public void intentarTomarColorRestante(int idJugador, int color) throws RemoteException  {

        if (!esEstadoOferta()) return;

        Jugador j = servicioJugadores.getJugadorPorId(idJugador);
        Color c = Color.getColorPorNumero(color - 1);

        if (!intentarTomarColor(j, c)) {
            notificar("onColorInvalido", idJugador);
            ofrecerSiguiente();
            return;
        }
        // si toma color pasa automaticamente al siguiente jugador
        avanzarOferta();
    }// Si es la oferta de restos, el jugador intenta tomar el color seleccionado. Si lo logra, se avanza al siguiente jugador en la oferta. Si no, se notifica que el color es invalido y se ofrece al siguiente jugador sin avanzar la oferta (el mismo jugador puede intentar otro color o pasar).

    public void pasarOfertaRestos(int idJugador) throws RemoteException  {
        if (!esEstadoOferta()) return;
        avanzarOferta(); // pasa al siguiente jugador (no recibe penalizacion)
    }

    private boolean intentarTomarColor(Jugador jugador, Color color) throws RemoteException  {

        int valor = servicioPuntos.tomarColor(jugador, color); //encargado de hacer la inserccion

        if (valor < 0) { //valida color
            notificar("onColorInvalido", jugador.getid());
            return false;
        }

        notificarTablasJugador(jugador); // Notificar cambios en la tabla del jugador

        notificar("onColorTomado",
                jugador.getid(),
                color.ordinal(),
                valor
        );

        // Actualizar posibles puntos (procesador ya modificado)
        notificar("actualizarResultadosXColor",
                procesador.getTablaColorValor()
        );

        return true;
    } //nucle de la accion "tomar color" - true pudo insertarse , false no pudo insertarse

    //OFERTA DE RESTOS.
    private void iniciarOfertaRestos() throws RemoteException {
        estado = EstadoPartida.OFRECIENDO_RESTOS_A_OTROS_JUGADORES;
        servicioTurnos.iniciarOferta(jugadoresPartida);
        ofrecerSiguiente();
    }

    private void finalizarTurno() throws RemoteException {

        notificar("onFinTurno", servicioTurnos.getRonda());
        if (servicioEstado.esFinDeTurno(jugadoresPartida)) {
            finalizarPartida();
            return;
        }
        if (esEstadoFinalizado()) return;
        servicioTurnos.avanzarTirador(jugadoresPartida);  // ROTAR TIRADOR ANTES del proximo turno
        estado = EstadoPartida.COMIENZO_TURNO;
        iniciarTurno();
    } //notifica fin de turno, decide si el juego termina sino rota al tirador y arranca el nuev otirno

    private void finalizarPartida() throws RemoteException {

        estado = EstadoPartida.PARTIDA_FINALIZADA; //fin partida

        servicioEstado.calcularResultadosFinales(jugadoresPartida); //calcula resutlados finales
        ResultadoPartida r = servicioEstado.getResultadoFinal(); //obtiene resultado final

        RankingHistorico ranking = new RankingHistorico();
        Object[] resultado = r.getResultadoPartida();

        String[] nombres = (String[]) resultado[0];
        int[] puntajesFinales = (int[]) resultado[3];

        for (int i = 0; i < nombres.length; i++) {
            ranking.sumarPuntos(nombres[i], puntajesFinales[i]);
        } //suma puntos en el ranking final

        if (idPartidaActual != 0) {
            servicioPersistencia.eliminarPorId(idPartidaActual);
            idPartidaActual = 0;
        } //elimina partida asociada a la partida finalizada.

        notificar("onPartidaFinalizada", r.getResultadoPartida());
        resetearPartida();
    } // finaliza partida,calcula rsultados,actualiza ranking historico, elimina partidas asociadas, notifica fin y resetea partida


    private void ofrecerSiguiente() throws RemoteException {

        if (servicioTurnos.esFinOferta(jugadoresPartida)) {
            if (servicioEstado.esFinDeTurno(jugadoresPartida)) {
                finalizarPartida();
            } else {
                finalizarTurno();
            }
            return;
        }
        Jugador siguiente = servicioTurnos.getJugadorOfertaActual(jugadoresPartida);
        notificar("onOfertaRestosA", siguiente.getid());
    }//si termino la rueda decide si finalizar turno o partida. sino notifica a quien jugdaor le toca ahora.

    private void avanzarOferta() throws RemoteException {
        servicioTurnos.avanzarOferta(jugadoresPartida);
        ofrecerSiguiente();
    }

    //CONSULTAS DE ESTADOS Y UTILIDADES
    private boolean esEstadoTurnoActual() throws RemoteException  {
        return estado == EstadoPartida.ESPERANDO_ACCION_JUGADOR_ACTUAL;
    }

    private boolean esEstadoOferta() throws RemoteException  {
        return estado == EstadoPartida.OFRECIENDO_RESTOS_A_OTROS_JUGADORES;
    }

    private boolean esEstadoFinalizado() {
        return estado == EstadoPartida.PARTIDA_FINALIZADA;
    }

    public void reintentarColor(int idJugador, int color) throws RemoteException {
        Jugador j = servicioJugadores.getJugadorPorId(idJugador);

        if (j == servicioTurnos.getJugadorActual())
            intentarInsertarColorTurnoActual(color);
        else
            intentarTomarColorRestante(idJugador, color);
    }

    public void saltar(int idJugador) throws RemoteException  {
        Jugador j = servicioJugadores.getJugadorPorId(idJugador);

        if (j == servicioTurnos.getJugadorActual())
            pasaTurnoActual();
        else
            pasarOfertaRestos(idJugador);
    }// "pasar/saltar" si el jugador actual pasa el turno dependiendo si esta en oferta de restos o no

    public List<Integer> obtenerIdsDeJugadores() throws RemoteException  {
        return servicioJugadores.getJugadores()
                .stream()
                .map(Jugador::getid)
                .toList();
    } //devuelve le id de todos los jugadores registrados en el servicio de jugadores

    public String obtenerNombreJugador(int idJugador) throws RemoteException  {
        Jugador j = servicioJugadores.getJugadorPorId(idJugador);
        return (j == null) ? null : j.getNombre();
    } //devuelve nombre de un jugador por id (null si no existe)

    @Override
    public int agregarJugador(String nombre) throws RemoteException {
        Jugador j = servicioJugadores.agregarJugador(nombre);
        return j.getid();
    } //crea un jugador nuevo en serviciojugadores y devuelve su id

    //CREAR/UNIRSE A PARTIDA Y ARMADO DE PARTIDA DESDE PERSISTENCIA
    @Override
    public boolean crearPartida(int idCreador, int cantidad) throws RemoteException {

        if (!servicioLobby.crearLobby(idCreador, cantidad))
            return false;

        notificar("partidaCreada", cantidad);

        Jugador j = servicioJugadores.getJugadorPorId(idCreador);
        notificar("jugadorUnido", idCreador, j.getNombre());

        return true;
    } //crea un lobby con la cantidad de jugadores esperada y el creador queda unido a ella.

    @Override
    public synchronized boolean unirseAPartida(int idJugador) throws RemoteException {
        if (estado == EstadoPartida.CARGANDO_PARTIDA) {
            return unirseAPartidaCargada(idJugador);
        }
        return unirseAPartidaNueva(idJugador);
    }// entrada unica para unirse a la partida. Si es cargada, se intenta unir a la partida cargada, sino se une a la nueva.

    private boolean unirseAPartidaNueva(int idJugador) throws RemoteException {

        if (!servicioLobby.unirJugador(idJugador))
            return false;

        Jugador j = servicioJugadores.getJugadorPorId(idJugador);
        notificar("jugadorUnido", idJugador, j.getNombre());

        if (servicioLobby.estaListo()) {
            reconstruirJugadoresDesdeLobby();
            iniciarPartida();
        }

        return true;
    }//une un jugador a la partida NUEVA, si se completa lobby arma la lista de jugadores desde el lobby y arranca la partida.

    private void reconstruirJugadoresDesdeLobby() {

        jugadoresPartida.clear();

        for (int id : servicioLobby.getJugadoresEnLobby()) {

            Jugador j = servicioJugadores.getJugadorPorId(id);

            j.getTablaJugador().reset(); //resetea tabla de jugadores para evitar "tablas sucias" al comenza partida

            jugadoresPartida.add(j);
        }
    }//construye la lista de jugadorespartida desde ids del lobby

    //PERSISTENCIA | LOBBY | RESTAURACION
    @Override
    public boolean cargarPartidaPorIndice(int indice) throws RemoteException {

        PartidaPersistida partida =
                servicioPersistencia.cargarPartidaPorIndice(indice);

        if (partida == null)
            return false;

        resetearPartida();
        reconstruirDesdePersistencia(partida);

        idPartidaActual = partida.getid();
        estado = EstadoPartida.CARGANDO_PARTIDA; //necesario para que los jugadores se unan restaurando datos

        return true;
    }//resetea estado actual, reconstruye estados desde la partida cargada, setea id de partida actual y estado de carga.

    private void reconstruirDesdePersistencia(PartidaPersistida partida) {

        jugadoresPartida.clear();

        // guardar snapshot REAL de lo cargado (sin convertirlo a TablaJugador)
        nombresCargados = partida.getNombres();   // size 4
        tablasCargadas  = partida.getTablas();    // size 4
        cantCargados    = partida.getCantidadJugadores();

        // placeholders para poder hacer set(slot, real)
        for (int i = 0; i < cantCargados; i++) {
            jugadoresPartida.add(null);
        }

        // restaurar turno/ronda
        servicioTurnos.setRonda(partida.getRondaActual());
        servicioTurnos.setIndiceJugadorActualCargado(partida.getIndiceJugadorActual());

        // lobby listo para esa cantidad
        servicioLobby.reset();
        servicioLobby.crearLobby(-1, cantCargados);
    } //prepara la reconstruccion desde persistencia, crea slots de jugadores para restaurarlos y arma un lobby con la cantidad cargada

    private boolean unirseAPartidaCargada(int idJugador) throws RemoteException {

        if (!servicioLobby.unirJugador(idJugador))
            return false;

        int slot = servicioLobby.getJugadoresEnLobby().size() - 1;
        if (slot < 0 || slot >= cantCargados) return false;

        Jugador real = servicioJugadores.getJugadorPorId(idJugador);

        // toma el nombre original
        String nombre = nombresCargados[slot];
        if (nombre != null) real.setNombre(nombre);

        // copiar DIRECTO desde la TablaGeneral persistida
        TablaGeneral tablaPersistida = tablasCargadas[slot];
        if (tablaPersistida != null) {
            real.getTablaJugador().copiarDesde(tablaPersistida);
        }

        // guardar al real en el slot
        jugadoresPartida.set(slot, real);

        notificar("jugadorUnido", idJugador, real.getNombre());

        if (servicioLobby.estaListo()) {

            int idx = servicioTurnos.getIndiceJugadorActualCargado();
            if (idx < 0 || idx >= jugadoresPartida.size()) idx = 0;

            servicioTurnos.setJugadorActual(jugadoresPartida.get(idx));
            iniciarPartida();
        }

        return true;
    }//cada jugador que se une toma su slot correspondiente, restaura su nombre y tabla desde lo cargado, y cuando se completa el lobby se setea el jugador actual desde lo cargado y arranca la partida.

    //GUARDADO | RANKING HISTORICO

    public boolean guardarPartida(String nombrePartida) throws RemoteException {

        if (estado == EstadoPartida.PARTIDA_FINALIZADA)
            return false;

        PartidaPersistida p = servicioPersistencia.guardarPartida(
                idPartidaActual,
                nombrePartida,
                jugadoresPartida,
                servicioTurnos,
                procesador
        );

        idPartidaActual = p.getid();
        notificar("onPartidaGuardada", idPartidaActual);
        return true;
    } //Guarda la partida actual si no finalizo

    @Override
    public String[] obtenerPartidasGuardadas() throws RemoteException {
        return servicioPersistencia.obtenerPartidas();
    }

    public void solicitarRankingHistorico(int idJugador) throws RemoteException {
        RankingHistorico ranking = new RankingHistorico();

        notificar(
                "onRankingHistorico",
                idJugador,
                ranking.obtenerRanking()
        );
    } //crea o consulta el ranking historico y se lo envia al jugador que lo solicito

    public void finalizarPartidaForzada() throws RemoteException {
        if (estado == EstadoPartida.PARTIDA_FINALIZADA)
            return;
        estado = EstadoPartida.PARTIDA_FINALIZADA;

        notificar("onPartidaAbortada");
        resetearPartida();
    } //permite abortar una partida, la marca como finalizada y resetea toda la estructura

    private void resetearPartida() {
        estado = EstadoPartida.INICIAL;
        servicioLobby.reset();
        jugadoresPartida.clear();
        servicioTurnos.reset();
        servicioEstado.reset();
        procesador.reset();
        idPartidaActual = 0;

        nombresCargados = null;
        tablasCargadas = null;
        cantCargados = 0;
    } //reset global de la partida, se llama al finalizar una partida o al abortarla forzadamente
}