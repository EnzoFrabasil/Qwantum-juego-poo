package Persistencia;
import Modelo.Jugador.RankingHistoricoJugador;

import java.io.*;
import java.util.*;

public class RankingHistorico {

    private final String archivo = "ranking_historico.dat";

    @SuppressWarnings("unchecked")
    private List<RankingHistoricoJugador> leer() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            return (List<RankingHistoricoJugador>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void guardar(List<RankingHistoricoJugador> lista) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(lista);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sumarPuntos(String nombre, int puntos) {
        List<RankingHistoricoJugador> lista = leer();

        RankingHistoricoJugador r = null;
        for (RankingHistoricoJugador e : lista) {
            if (e.getNombreJugador().equalsIgnoreCase(nombre)) {
                r = e;
                break;
            }
        }

        if (r == null)
            lista.add(new RankingHistoricoJugador(nombre, puntos));
        else
            r.sumarPuntos(puntos);

        lista.sort((a,b)->b.getPuntosAcumulados() - a.getPuntosAcumulados());
        guardar(lista);
    }

    public List<RankingHistoricoJugador> obtenerRanking() {
        List<RankingHistoricoJugador> lista = leer();
        lista.sort((a,b)->b.getPuntosAcumulados() - a.getPuntosAcumulados());
        return lista;
    }
}


