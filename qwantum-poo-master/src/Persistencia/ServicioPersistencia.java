package Persistencia;

import Modelo.Dados.ProcesadorResultadosDados;
import Modelo.Jugador.Jugador;
import Modelo.ServicioTurnos;
import Modelo.Tablas.TablaGeneral;
import java.util.List;

public class ServicioPersistencia {

    AdministradorPersistencia admin = new AdministradorPersistencia();

    public PartidaPersistida exportarPartida(
            int idActual,
            String nombrePartida,
            List<Jugador> jugadores,
            Jugador jugadorActual,
            int rondaActual,
            int[][] resultadosXColor
    ) {
        // si no hay id se genera uno sino actualiza esa misma partida
        int id = (idActual == 0)
                ? IdPersistencia.generarNuevoId()
                : idActual;
        //estructura fija para 4 jugadores, no importa que sean menos
        String[] nombres = new String[4];
        TablaGeneral[] tablas = new TablaGeneral[4];
        //copia los datos del estado actual del juego a la estructura de persistencia, respetando el orden de los jugadores
        int indiceActual = 0;

        for (int i = 0; i < jugadores.size(); i++) {
            Jugador j = jugadores.get(i);

            nombres[i] = j.getNombre();

            tablas[i] = j.getTablaJugador().clonar();

            if (j == jugadorActual) {
                indiceActual = i;
            }
        }
        // se construye el snapshot final
        return new PartidaPersistida(
                id,
                nombrePartida,
                rondaActual,
                nombres,
                tablas,
                indiceActual,
                resultadosXColor
        );
    }

    public PartidaPersistida guardarPartida(
            int idActual,
            String nombrePartida,
            List<Jugador> jugadores,
            ServicioTurnos turnos,
            ProcesadorResultadosDados procesador
    ) {
        // arma snapshot con estado actual (turno/ronda/resultados)
        PartidaPersistida p = exportarPartida(
                idActual,
                nombrePartida,
                jugadores,
                turnos.getJugadorActual(),
                turnos.getRonda(),
                procesador.getTablaColorValor()
        );
        // guarda el archivo (en realidad actualiza la lista y reescribe todo)
        admin.guardarPartida(p);
        return p;
    }

    public PartidaPersistida cargarPartidaPorId(int id) {
        for (PartidaPersistida p : admin.cargarPartidas()) {
            if (p.getid() == id)
                return p;
        }
        return null; // no se encontro partida con ese id
    }

    public PartidaPersistida cargarPartidaPorIndice(int indice) {

        PartidaPersistida[] partidas = admin.cargarPartidas();

        if (indice < 0 || indice >= partidas.length)
            return null;

        return partidas[indice];
    }

    public void eliminarPorId(int id) {
        admin.eliminarPartidaPorId(id);
    }

    public String[] obtenerPartidas() {

        PartidaPersistida[] partidas = admin.cargarPartidas();

        String[] resultado = new String[partidas.length];

        for (int i = 0; i < partidas.length; i++) {
            PartidaPersistida p = partidas[i];
            resultado[i] =
                    p.getNombre()
                            + " | Jugadores: " + p.getCantidadJugadores()
                            + " | Ronda: " + p.getRondaActual();
        }
        return resultado;
    }

}


