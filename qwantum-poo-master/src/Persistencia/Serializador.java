package Persistencia;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Serializador {

    private final String fileName;

    public Serializador(String fileName) {
        this.fileName = fileName;
    }

    // guarda el objeto SOLO, sobrescribiendo archivo
    public boolean writeOneObject(Object obj) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(obj);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // agrega un objeto sin reescribir cabecera
    public boolean addOneObject(Object obj) {
        try (FileOutputStream fos = new FileOutputStream(fileName, true);
             AddableObjectOutputStream oos = new AddableObjectOutputStream(fos)) {

            oos.writeObject(obj);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // lee TODOS los objetos del archivo
    public Object[] readObjects() {
        List<Object> lista = new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {

            while (true) {
                lista.add(ois.readObject());
            }

        } catch (EOFException eof) {
            // fin normal, no es error
        } catch (Exception e) {
            System.out.println("No se pudo leer el archivo " + fileName);
        }

        return lista.toArray();
    }
}


