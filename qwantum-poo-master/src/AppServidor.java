import Modelo.ModeloJuego;
import ar.edu.unlu.rmimvc.servidor.Servidor;

public class AppServidor {

    public static void main(String[] args) {
        try {
            Servidor servidor = new Servidor("127.0.0.1", 8888);
            ModeloJuego modelo = new ModeloJuego();
            servidor.iniciar(modelo);
            System.out.println("Servidor iniciado en 127.0.0.1:8888");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
