package Vista.Gui;

import Controlador.Controlador;
import Modelo.Jugador.RankingHistoricoJugador;
import Vista.IVista;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VistaJugadorGUI extends JFrame implements IVista {
    private CardLayout layout;
    private JPanel root; //intercambia entre juego y menu principal
    private int miId;

    // PANELES
    private Controlador controlador;
    private PanelEstado panelEstado; // barra superior del juego (informa a los jugadores)
    private PanelDados panelDados; // panel de dados (izquierda superior)
    private PanelPuntosPosibles panelPuntos;// panel de puntos posibles (izquierda inferior)
    private PanelTableroCentral panelTablero; // panel del tablero central (centro) muestra los colores y resultados de cada jugador
    private PanelEventos panelEventos; //panel de eventos (logs) solo muestra texto (derecha)
    private PanelAcciones panelAcciones; // barra de acciones (insertar, pasar, finalizar)

    private PanelMenu panelMenu;
    private JPanel panelJuego;

    private String nombreJugador;

    private enum Espera {
        NADA, //deberia estar bloqueado
        ACCION, //es su turno espera una accion (insertar color o pasar)
        RESTOS, //oferta de restos espera una accion (insertar color o pasar)
        COLOR_INVALIDO //espera que el jugador intente insertar un color nuevamente o pase
    }
    private Espera ultimaEspera = Espera.NADA;
    private Espera esperaActual = Espera.NADA;
    private EstadoVista estadoVista = EstadoVista.MENU;
    private boolean pasoOfertaRestos = false;

    public VistaJugadorGUI() {
        setTitle("QWANTUM");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true); // redimensionar ventana

        layout = new CardLayout();
        root = new JPanel(layout);

        // Crear paneles
        panelMenu = new PanelMenu();
        panelJuego = crearPanelJuego();

        // Agregar a cardlayaout
        root.add(panelMenu, "MENU");
        root.add(panelJuego, "JUEGO");

        add(root);
        layout.show(root, "MENU");

        setVisible(true);
    }

    private JPanel crearPanelJuego() {
        JPanel panel = new JPanel(new BorderLayout());

        panelEstado = new PanelEstado();
        panel.add(panelEstado, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel izquierda = new JPanel();
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));

        panelDados = new PanelDados();
        panelPuntos = new PanelPuntosPosibles();

        izquierda.add(panelDados);
        izquierda.add(Box.createVerticalStrut(10));
        izquierda.add(panelPuntos);

        panelTablero = new PanelTableroCentral();
        panelEventos = new PanelEventos();

        centro.add(izquierda, BorderLayout.WEST);
        centro.add(panelTablero, BorderLayout.CENTER);
        centro.add(panelEventos, BorderLayout.EAST);

        panel.add(centro, BorderLayout.CENTER);

        panelAcciones = new PanelAcciones();
        panel.add(panelAcciones, BorderLayout.SOUTH);

        return panel;
    }

    @Override
    public void mostrarMenuInicial(int idJugador, Controlador controlador) {
        this.miId = idJugador;
        estadoVista = EstadoVista.MENU;
        esperaActual = Espera.NADA;

        panelAcciones.deshabilitarTodo();
        panelMenu.limpiarEventos();
        layout.show(root, "MENU");
    }

    @Override
    public void comenzarPartida() {
        estadoVista = EstadoVista.JUEGO;
        layout.show(root, "JUEGO");
        panelEventos.agregarEvento("La partida ha comenzado");
    }

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
        panelMenu.setControlador(controlador);
        panelAcciones.setVista(this);
    }

    @Override
    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
        panelMenu.setJugador(nombreJugador);
        panelEstado.setJugador(nombreJugador);
    }

    @Override
    public void miTurno(int ronda) {
        // Ejecutar cambios de GUI en el EDT para evitar condiciones de carrera
        SwingUtilities.invokeLater(() -> {
            panelEstado.setRonda(ronda);

            // Si el jugador paso durante la oferta de restos, al comenzar su turno
            // debe poder realizar la acción principal.
            if (esperaActual == Espera.NADA && (pasoOfertaRestos || ultimaEspera == Espera.RESTOS)) {
                esperaActual = Espera.ACCION;
                refrescarBotones();
            }
            // limpiar banderas relacionadas
            pasoOfertaRestos = false;
            ultimaEspera = Espera.NADA;
        });
    }

    @Override
    public void turnoDeOtroJugador(String nombre, int ronda) {
        panelEstado.setTurno(nombre);
        panelEstado.setRonda(ronda);
    }

    @Override
    public void actualizarDados(int[][] tirada) {
        panelDados.limpiarDados();
        panelDados.actualizarDados(tirada);
    }

    @Override
    public void actualizarResultadosXColor(int[][] arr) {
        panelPuntos.actualizarPuntos(arr);
    }

    @Override
    public void actualizarMiTabla(Object tablas) {
        panelTablero.actualizarTablero(tablas);
    }

    @Override
    public void colorInvalido() {
        SwingUtilities.invokeLater(() -> {
            mostrarMensaje("Color invalido. Reintenta o pasa.");
            esperaActual = Espera.COLOR_INVALIDO;
            refrescarBotones();
        });
    }

    @Override
    public void ColorTomado(String nombreJugador, int color, int valor) {
        panelEventos.agregarEvento(
                nombreJugador +
                        " tomo el color " + nombreColor(color) +
                        " y sumo " + valor + " puntos"
        );
    }

    private String nombreColor(int color) {
        return switch (color) {
            case 0 -> "VIOLETA";
            case 1 -> "AZUL";
            case 2 -> "ROJO";
            case 3 -> "AMARILLO";
            default -> "DESCONOCIDO";
        };
    }

    @Override
    public void mostrarMensaje(String msg) {
        if (estadoVista == EstadoVista.MENU) {
            panelMenu.agregarEvento(msg);
        } else {
            panelEventos.agregarEvento(msg);
        }
    }

    @Override
    public void pedirAccionJugador() {
        SwingUtilities.invokeLater(() -> {
            esperaActual = Espera.ACCION;
            refrescarBotones();
        });
    }

    @Override
    public void finDeTurno(int ronda) {
        panelEventos.agregarEvento("=== Fin de la ronda " + ronda + " ===");
    }

    @Override
    public void mostrarRanking(List<RankingHistoricoJugador> ranking) {

        SwingUtilities.invokeLater(() -> {

            JDialog dialog = new JDialog(this, "Ranking", true);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setSize(400, 300);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout(10, 10));

            // titulo
            JLabel titulo = new JLabel("RANKING", SwingConstants.CENTER);
            titulo.setFont(new Font("Arial", Font.BOLD, 22));
            titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            dialog.add(titulo, BorderLayout.NORTH);

            // contenido
            JTextArea area = new JTextArea();
            area.setEditable(false);
            area.setFocusable(false);
            area.setOpaque(false);
            area.setFont(new Font("Monospaced", Font.BOLD, 14));
            area.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

            StringBuilder sb = new StringBuilder();

            if (ranking == null || ranking.isEmpty()) {
                sb.append("No hay datos de ranking.");
            } else {
                for (int i = 0; i < ranking.size(); i++) {
                    RankingHistoricoJugador r = ranking.get(i);
                    sb.append(String.format(
                            "%d) %-15s %5d pts\n",
                            i + 1,
                            r.getNombreJugador(),
                            r.getPuntosAcumulados()
                    ));
                }
            }

            area.setText(sb.toString());

            dialog.add(area, BorderLayout.CENTER);

            // boton
            JButton ok = new JButton("OK");
            ok.setFont(new Font("Arial", Font.BOLD, 14));
            ok.addActionListener(e -> dialog.dispose());

            JPanel south = new JPanel();
            south.add(ok);
            dialog.add(south, BorderLayout.SOUTH);

            dialog.setVisible(true);
        });
    }

    @Override
    public void menuFinalizarPartida() {

        Object[] opciones = {
                "Guardar y salir",
                "Salir sin guardar"
        };

        int op = JOptionPane.showOptionDialog(
                this,
                "¿Que desea hacer?",
                "Finalizar partida",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (op == 0) {
            String nombre = JOptionPane.showInputDialog(
                    this,
                    "Nombre de la partida:"
            );
            if (nombre != null && !nombre.isBlank()) {
                controlador.guardarPartida(nombre);
            }
        }

        controlador.finalizarPartida();
    }


    @Override
    public void mostrarPartidasGuardadas(String[] partidas) {

        if (partidas.length == 0) {
            mostrarMensaje("No hay partidas guardadas.");
            return;
        }

        StringBuilder sb = new StringBuilder("Elegi una partida:\n");
        for (int i = 0; i < partidas.length; i++) {
            sb.append(i + 1).append(") ").append(partidas[i]).append("\n");
        }
        sb.append("0) Cancelar");

        String input = JOptionPane.showInputDialog(this, sb.toString());
        if (input == null) return;

        try {
            int op = Integer.parseInt(input);

            if (op == 0) return;

            if (op < 1 || op > partidas.length) {
                mostrarMensaje("Opcion invalida.");
                return;
            }

            controlador.cargarPartidaPorIndice(op - 1);

        } catch (NumberFormatException e) {
            mostrarMensaje("Opcion invalida.");
        }
    }

    @Override
    public void volverAlMenuPrincipal() {
        esperaActual = Espera.NADA;
        estadoVista = EstadoVista.MENU;

        panelAcciones.deshabilitarTodo();
        layout.show(root, "MENU");
    }

    @Override
    public void ofertaDeRestos() {
        SwingUtilities.invokeLater(() -> {
            esperaActual = Espera.RESTOS;
            refrescarBotones();
        });
    }

    @Override
    public void mostrarResultadosFinales(
            String[] nombres,
            int[] puntos,
            int[] faltas,
            int[] puntajesFinales
    ) {
        SwingUtilities.invokeLater(() -> {

            JDialog dialog = new JDialog(this, "Resultados Finales", true);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setSize(450, 350);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout(10, 10));

            //TITULO
            JLabel titulo = new JLabel("PARTIDA FINALIZADA", SwingConstants.CENTER);
            titulo.setFont(new Font("Arial", Font.BOLD, 22));
            titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            dialog.add(titulo, BorderLayout.NORTH);

            //CONTENIDO
            JTextArea area = new JTextArea();
            area.setEditable(false);
            area.setFocusable(false);
            area.setOpaque(false);
            area.setFont(new Font("Monospaced", Font.BOLD, 14));
            area.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

            StringBuilder sb = new StringBuilder();

            // Ganador
            sb.append("GANADOR\n");
            sb.append(String.format(
                    "%s | Puntos: %d | Faltas: %d | Final: %d\n\n",
                    nombres[0],
                    puntos[0],
                    faltas[0],
                    puntajesFinales[0]
            ));

            sb.append("CLASIFICACION FINAL\n");

            for (int i = 0; i < nombres.length; i++) {
                sb.append(String.format(
                        "%d) %-15s %5d pts\n",
                        i + 1,
                        nombres[i],
                        puntajesFinales[i]
                ));
            }

            area.setText(sb.toString());
            dialog.add(area, BorderLayout.CENTER);

            JButton ok = new JButton("OK");
            ok.setFont(new Font("Arial", Font.BOLD, 14));
            ok.addActionListener(e -> {
                dialog.dispose();
                volverAlMenuPrincipal();
            });

            JPanel south = new JPanel();
            south.add(ok);
            dialog.add(south, BorderLayout.SOUTH);

            dialog.setVisible(true);
        });
    }

    private JButton btnCrear;
    private JButton btnUnirse;
    private JButton btnCargar;
    private JButton btnRanking;

    private JPanel crearMenuPrincipal() {
        JPanel menu = new JPanel(new GridLayout(5, 1, 10, 10));
        menu.setBorder(BorderFactory.createEmptyBorder(80, 250, 80, 250));

        JLabel titulo = new JLabel("QWANTUM", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 26));

        btnCrear = new JButton("Crear partida");
        btnUnirse = new JButton("Unirse a partida");
        btnCargar = new JButton("Cargar partida");
        btnRanking = new JButton("Ver ranking");

        menu.add(titulo);
        menu.add(btnCrear);
        menu.add(btnUnirse);
        menu.add(btnCargar);
        menu.add(btnRanking);

        return menu;
    }

    private enum EstadoVista {
        MENU,
        JUEGO
    }

    public void insertarColor(int color) {
        ultimaEspera = esperaActual;
        switch (esperaActual) {
            case ACCION -> controlador.jugadorActualInsertaColor(color);
            case RESTOS -> controlador.jugadorSecundarioInsertaColor(color);
            case COLOR_INVALIDO -> controlador.reintentarColor(color);
        }
        esperaActual = Espera.NADA;
        refrescarBotones();
    }

    public void pasar() {
        ultimaEspera = esperaActual;
        switch (esperaActual) {
            case ACCION -> controlador.jugadorActualPasa();
            case RESTOS -> {
                // marcar que el jugador local paso durante la oferta de restos
                pasoOfertaRestos = true;
                controlador.jugadorSecundarioPasa();
            }
            case COLOR_INVALIDO -> controlador.saltar();
        }
        esperaActual = Espera.NADA;
        refrescarBotones();
    }

    private void refrescarBotones() {

        panelAcciones.deshabilitarTodo();

        switch (esperaActual) {
            case ACCION -> panelAcciones.mostrarAccionesTurnoPrincipal();
            case RESTOS -> panelAcciones.mostrarOfertaRestos();
            case COLOR_INVALIDO -> panelAcciones.mostrarColorInvalido();
            case NADA -> { /* todo apagado */ }
        }
    }
    @Override
    public void setRonda(int ronda) {
        SwingUtilities.invokeLater(() -> {
            panelEstado.setRonda(ronda);
        });
    }

    @Override
    public void setTiradorRonda(String nombre) {
        SwingUtilities.invokeLater(() -> {
            panelEstado.setTirador(nombre);
        });
    }

    @Override
    public void setTurnoActual(String nombre) {
        SwingUtilities.invokeLater(() -> {
            // muestra "tu" solo si el turno interno es del jugador local
            if (nombre.equals(nombreJugador)) {
                panelEstado.setTurno(nombre + " (TU)");
            } else {
                panelEstado.setTurno(nombre);
            }
        });
    }
}
