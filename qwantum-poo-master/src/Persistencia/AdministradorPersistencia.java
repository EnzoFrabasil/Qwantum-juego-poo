package Persistencia;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AdministradorPersistencia {

    private final String archivoPartidas = "partidas_pausadas.dat";

    @SuppressWarnings("unchecked")
    private List<PartidaPersistida> leerLista() {
        //si el archivo no existe, devuelve la lista vacia
        File f = new File(archivoPartidas);
        if (!f.exists()) return new ArrayList<>();
        //lee un objeto de la lista
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(f))) {

            return (List<PartidaPersistida>) ois.readObject();

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void escribirLista(List<PartidaPersistida> lista) {

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(archivoPartidas))) {

            oos.writeObject(lista);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }// sobrescribe el archivo completo con la nueva lista, siempre queda una unica cabecera valida.

    public boolean guardarPartida(PartidaPersistida partida) {
        List<PartidaPersistida> lista = leerLista(); // Carga lista
        lista.removeIf(p -> p.getid() == partida.getid()); // Si ya existe una partida con el mismo id, la eliminamos para "reemplazar"
        lista.add(partida); //agrega nueva version
        escribirLista(lista); //reescribe el archivo completo con la nueva lista
        return true;
    }

    public PartidaPersistida[] cargarPartidas() {
        List<PartidaPersistida> lista = leerLista();
        return lista.toArray(new PartidaPersistida[0]);
    }// devuelve todas las partidas del archivo como array

    public boolean eliminarPartidaPorId(int id) {
        List<PartidaPersistida> lista = leerLista();
        boolean removed = lista.removeIf(p -> p.getid() == id);
        escribirLista(lista);
        return removed;
    }//carga lista, elimina por id, reescribe y avisa si borroalgo

    public int generarIdPartida() {
        return IdPersistencia.generarNuevoId();
    }
}

/*
Siempre guardo las partidas con estructura fija de 4 jugadores.
Los jugadores que no existen van como null.
El archivo se reescribe correctamente con una sola cabecera válida.
Asi el archivo ya no depende de cuántos jugadores tenga la primera partida.
*/


