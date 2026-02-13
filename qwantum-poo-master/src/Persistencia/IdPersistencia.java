package Persistencia;

import java.io.*;

public class IdPersistencia {

    private static final String ARCHIVO_ID = "ultimo_id.dat";

    public static int cargarUltimoId() {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(ARCHIVO_ID))) {
            return dis.readInt();
        } catch (IOException e) {
            return 0; // no existe todavia
        }
    }

    private static void guardarUltimoId(int id) {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(ARCHIVO_ID))) {
            dos.writeInt(id);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando ID", e);
        }
    }// sobrescribe el archivo con el int nuevo.

    public static int generarNuevoId() {
        int ultimo = cargarUltimoId();
        int nuevo = ultimo + 1;
        guardarUltimoId(nuevo);
        return nuevo;
    } // incrementa y persiste.
}

