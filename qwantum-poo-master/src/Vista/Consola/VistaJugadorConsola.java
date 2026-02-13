package Vista.Consola;

import java.util.List;
import java.util.Scanner;
import Modelo.Jugador.RankingHistoricoJugador;
import Modelo.Util.Color;
import Vista.IVista;
import Controlador.Controlador;
import javax.swing.*;

public class VistaJugadorConsola implements IVista {

    private final Scanner sc = new Scanner(System.in);
    private Controlador controlador;
    private String nombreJugador;

    private volatile boolean esperandoAccion = false;
    private volatile boolean esperandoRestos = false;
    private volatile boolean esperandoColorInvalido = false;

    private int rondaActual = 0;
    private String tiradorRonda = "-";
    private String turnoActual = "-";

    public VistaJugadorConsola() {
        iniciarLoopInput();
    }

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
    }

    private void iniciarLoopInput() {
        Thread t = new Thread(() -> {
            while (true) {

                if (esperandoAccion) {
                    menuAccionJugador();
                    esperandoAccion = false;
                }

                if (esperandoRestos) {
                    menuOfertaRestos();
                    esperandoRestos = false;
                }

                if (esperandoColorInvalido) {
                    menuColorInvalido();
                    esperandoColorInvalido = false;
                }

                try {
                    Thread.sleep(50);
                } catch (InterruptedException ignored) {
                }
            }
        });

        t.setDaemon(true);
        t.start();
    }

    private int leerInt() {
        while (true) {
            try {
                System.out.print("> ");
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    private String leerLinea() {
        return sc.nextLine().trim();
    }

    @Override
    public void pedirAccionJugador() {
        esperandoAccion = true;
    }

    @Override
    public void ofertaDeRestos() {
        esperandoRestos = true;
    }

    @Override
    public void colorInvalido() {
        esperandoColorInvalido = true;
    }

    //menu de juego
    private void menuAccionJugador() {
        System.out.println("\nAccion para " + nombreJugador);
        System.out.println("1) Insertar color");
        System.out.println("2) Pasar turno");
        System.out.println("3) Finalizar partida");

        int op = leerInt();

        switch (op) {
            case 1 -> {
                System.out.print("Color (1-4): ");
                controlador.jugadorActualInsertaColor(leerInt());
            }
            case 2 -> controlador.jugadorActualPasa();
            case 3 -> menuFinalizarPartida();
        }
    }

    private void menuOfertaRestos() {
        System.out.println("\nTomar puntos restantes");
        System.out.println("1) Tomar");
        System.out.println("2) Pasar");

        int op = leerInt();

        if (op == 1) {
            System.out.print("Color (1-4): ");
            controlador.jugadorSecundarioInsertaColor(leerInt());
        } else {
            controlador.jugadorSecundarioPasa();
        }
    }

    private void menuColorInvalido() {
        System.out.println("\nColor invalido");
        System.out.println("1) Reintentar");
        System.out.println("2) Pasar");

        int op = leerInt();

        if (op == 1) {
            System.out.print("Color (1-4): ");
            controlador.reintentarColor(leerInt());
        } else {
            controlador.saltar();
        }
    }

    //menu inicial
    @Override
    public void mostrarMenuInicial(int miId, Controlador controlador) {
        while (true) {
            System.out.println("\n=== QWANTUM ===");
            System.out.println("1) Crear partida");
            System.out.println("2) Unirse a partida");
            System.out.println("3) Cargar partida");
            System.out.println("4) Ver ranking");
            System.out.println("5) Reglas");

            int op = leerInt();

            switch (op) {
                case 1 -> {
                    System.out.print("Cantidad jugadores (2-4): ");
                    controlador.crearPartida(leerInt());
                    return;
                }
                case 2 -> {
                    controlador.unirseAPartida(miId);
                    return;
                }
                case 3 -> controlador.solicitarPartidasGuardadas(); // puede volver
                case 4 -> controlador.verRanking();
                case 5 -> mostrarReglas();
            }
        }
    }
    //salidas
    @Override
    public void menuFinalizarPartida() {

        System.out.println("\n1) Guardar y salir");
        System.out.println("2) Salir sin guardar");

        int op = leerInt();

        if (op == 1) {
            System.out.print("Nombre de la partida: ");
            controlador.guardarPartida(leerLinea());
        }

        controlador.finalizarPartida();
    }

    @Override
    public void actualizarDados(int[][] tirada) {
        System.out.println("\n[DADOS] ");
        for (int[] d : tirada) {
            int color = d[0];
            int valor = d[1];
            System.out.print("[" + valor + "-" + Color.getColorPorNumero(color) + "] ");
        }
        System.out.println();
    }

    @Override
    public void actualizarResultadosXColor(int[][] arr) {
        System.out.println("\n[PUNTOS POSIBLES POR COLOR]");
        for (int[] c : arr) {
            int color = c[0];
            int valor = c[1];
            System.out.println(Color.getColorPorNumero(color) + " = " + valor);
        }
    }

    @Override
    public void actualizarMiTabla(Object tablasObj) {
        System.out.println("\n[TABLA] Jugador --> " + nombreJugador);

        @SuppressWarnings("unchecked")
        List<int[]> tablas = (List<int[]>) tablasObj;

        String[] nombres = {"VIOLETA", "AZUL", "ROJO", "AMARILLO"};

        // Filas de colores
        for (int i = 0; i < 4; i++) {
            int[] fila = tablas.get(i);
            System.out.print(nombres[i] + ": ");
            for (int j = 0; j < fila.length; j++) {
                System.out.print("[" + (j + 1) + ":" + fila[j] + "] ");
            }
            System.out.println();
        }

        // Tabla resultados
        int[] resultados = tablas.get(4);
        System.out.print("Resultados: ");
        for (int v : resultados) System.out.print("[" + v + "] ");
        System.out.println();

        // Tabla faltas
        int[] faltas = tablas.get(5);
        System.out.print("Faltas: ");
        for (int i = 0; i < faltas.length; i++) {
            if (faltas[i] == 1) System.out.print("[" + (-(i + 1)) + "] ");
            else System.out.print("[0] ");
        }
        System.out.println();

        // Total
        int sumaResultados = 0;
        for (int v : resultados) sumaResultados += v;
        int penalizacion = 0;
        for (int i = 0; i < faltas.length; i++) {
            if (faltas[i] == 1) penalizacion += -(i + 1);
        }
        int total = sumaResultados + penalizacion;
        System.out.println("Total: [" + total + "]");


    }

    @Override
    public void finDeTurno(int ronda) {
        System.out.println("\n=== Fin de la ronda " + ronda + " ===");
    }

    @Override
    public void ColorTomado(String nombreJugador, int color, int valor) {
        System.out.println("\n>>> El jugador " + nombreJugador +
                " tomo " + Color.getColorPorNumero(color) +
                " (" + valor + ")");
    }

    @Override
    public void comenzarPartida() {
        System.out.println("\n=== La partida ha comenzado ===\n");
    }

    @Override
    public void mostrarRanking(List<RankingHistoricoJugador> ranking) {
        System.out.println("\n===== RANKING =====");
        for (int i = 0; i < ranking.size(); i++) {
            RankingHistoricoJugador r = ranking.get(i);
            System.out.println((i + 1) + ") " + r.getNombreJugador() + " | " + r.getPuntosAcumulados());
        }
        System.out.println("==================\n");
        System.out.println("ENTER para volver...");
        sc.nextLine(); // pausa
    }

    @Override
    public void mostrarResultadosFinales(
            String[] nombres,
            int[] puntos,
            int[] faltas,
            int[] puntajesFinales
    ) {
        System.out.println();
        System.out.println("===== PARTIDA FINALIZADA =====");

        System.out.println("\n==== GANADOR ====");
        System.out.println(
                nombres[0] +
                        " | Puntos: " + puntos[0] +
                        " | Faltas: " + faltas[0] +
                        " | Puntaje Final: " + puntajesFinales[0]
        );

        System.out.println("\n===== CLASIFICACION FINAL =====");
        for (int i = 0; i < nombres.length; i++) {
            System.out.println(
                    (i + 1) + ") " + nombres[i] +
                            " | Puntaje Final: " + puntajesFinales[i]
            );
        }

        new Thread(() ->
                mostrarMenuInicial(controlador.getMiJugadorId(), controlador)
        ).start();
    }

    @Override
    public void mostrarPartidasGuardadas(String[] p) {

        if (p.length == 0) {
            System.out.println("\nNo hay partidas guardadas.");
            return; // vuelve al menu
        }

        System.out.println("\n=== PARTIDAS GUARDADAS ===");
        for (int i = 0; i < p.length; i++) {
            System.out.println((i + 1) + ") " + p[i]);
        }

        System.out.print("Elegi una partida (0 para cancelar): ");
        int op = leerInt();

        if (op == 0) {
            return; // vuelve al menu
        }

        if (op < 1 || op > p.length) {
            System.out.println("Opcion invalida.");
            return; // vuelve al menu
        }

        controlador.cargarPartidaPorIndice(op - 1);
    }

    @Override
    public void volverAlMenuPrincipal() {

        cancelarEsperas();

        System.out.println("\n=== PARTIDA FINALIZADA ===");

        new Thread(() ->
                mostrarMenuInicial(controlador.getMiJugadorId(), controlador)
        ).start();
    }

    @Override
    public void setRonda(int ronda) {
        if (this.rondaActual == ronda) return;
        this.rondaActual = ronda;
        System.out.println("\n[Ronda " + ronda + " ]");
    }

    @Override
    public void setTiradorRonda(String nombre) {
        if (nombre != null && nombre.equals(this.tiradorRonda)) return;
        this.tiradorRonda = nombre;
        System.out.println("[Tirador de la ronda : " + nombre + " ]");
    }

    @Override
    public void setTurnoActual(String nombre) {
        if (nombre != null && nombre.equals(this.turnoActual)) return;
        this.turnoActual = nombre;
        System.out.println("[Turno de " + nombre + " ]");
    }

    private void cancelarEsperas() {
        esperandoAccion = false;
        esperandoRestos = false;
        esperandoColorInvalido = false;
    }

    @Override
    public void mostrarMensaje(String msg) {
        System.out.println("\n" + msg);
    }

    @Override
    public void miTurno(int ronda) {}

    @Override
    public void turnoDeOtroJugador(String nombreJugador, int ronda) {}

    private String cargarReglasTxt() {
        try (var in = getClass().getClassLoader().getResourceAsStream("Recursos/Reglas.txt")) {

            if (in == null) {
                return "No se encontro el archivo";
            }

            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "Error leyendo reglas: " + e.getMessage();
        }
    }

    private void mostrarReglas() {
        System.out.println("\n===== REGLAS =====");
        System.out.println(cargarReglasTxt());
        System.out.println("==================\n");
        System.out.println("ENTER para volver...");
        sc.nextLine(); // pausa
    }
}