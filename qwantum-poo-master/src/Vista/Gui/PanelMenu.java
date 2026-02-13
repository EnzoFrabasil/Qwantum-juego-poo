package Vista.Gui;

import Controlador.Controlador;

import javax.swing.*;
import java.awt.*;

public class PanelMenu extends JPanel {

    private JLabel lblJugador;
    private JTextArea areaEventos;

    private JButton btnCrear;
    private JButton btnUnirse;
    private JButton btnCargar;
    private JButton btnRanking;
    private JButton btnReglas;

    private Controlador controlador;

    public PanelMenu() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        crearEncabezado(); //superior
        crearCentro(); //botones
        crearEventos(); // logs inferior
    }

    private void crearEncabezado() {
        JPanel top = new JPanel(new BorderLayout());

        lblJugador = new JLabel("Jugador: -");
        lblJugador.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel titulo = new JLabel("QWANTUM", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 26));

        top.add(lblJugador, BorderLayout.WEST);
        top.add(titulo, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
    }

    private void crearCentro() {
        JPanel centro = new JPanel();
        centro.setBorder(BorderFactory.createEmptyBorder(40, 200, 40, 200));
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        // 2x2
        JPanel grid = new JPanel(new GridLayout(2, 2, 15, 15));

        btnCrear = new JButton("Crear partida");
        btnUnirse = new JButton("Unirse a partida");
        btnCargar = new JButton("Cargar partida");
        btnRanking = new JButton("Ver ranking");
        btnReglas = new JButton("Reglas");

        Dimension tam = new Dimension(260, 45);
        for (JButton b : new JButton[]{btnCrear, btnUnirse, btnCargar, btnRanking, btnReglas}) {
            b.setPreferredSize(tam);
        }

        grid.add(btnCrear);
        grid.add(btnUnirse);
        grid.add(btnCargar);
        grid.add(btnRanking);

        // fila de reglas centrado
        JPanel filaReglas = new JPanel(new FlowLayout(FlowLayout.CENTER));
        filaReglas.add(btnReglas);

        centro.add(grid);
        centro.add(Box.createVerticalStrut(15));
        centro.add(filaReglas);

        add(centro, BorderLayout.CENTER);
    }


    //eventos lobby
    private void crearEventos() {

        areaEventos = new JTextArea(6, 20);
        areaEventos.setEditable(false);      // no escribir
        areaEventos.setFocusable(false);     // no cursor
        areaEventos.setOpaque(false);        // estilo cartel
        areaEventos.setLineWrap(true);
        areaEventos.setWrapStyleWord(true);

        areaEventos.setFont(new Font("Monospaced", Font.BOLD, 13));
        areaEventos.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        JScrollPane scroll = new JScrollPane(areaEventos);
        scroll.setBorder(BorderFactory.createTitledBorder("Eventos"));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        add(scroll, BorderLayout.SOUTH);
    }

    public void setControlador(Controlador controlador) {
        this.controlador = controlador;

        btnCrear.addActionListener(e -> {
            String s = JOptionPane.showInputDialog(
                    this,
                    "Cantidad jugadores (2-4)"
            );
            if (s != null)
                controlador.crearPartida(Integer.parseInt(s));
        });

        btnUnirse.addActionListener(e ->
                controlador.unirseAPartida(controlador.getMiJugadorId())
        );

        btnCargar.addActionListener(e ->
                controlador.solicitarPartidasGuardadas()
        );

        btnRanking.addActionListener(e ->
                controlador.verRanking()
        );
        btnReglas.addActionListener(e -> mostrarReglas());

    }

    private void mostrarReglas() {
        java.net.URL url = getClass().getClassLoader()
                .getResource("imagenes/Qwantum-Reglas.jpg");

        if (url == null) {
            JOptionPane.showMessageDialog(this,
                    "No se encontraron imagenes",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ImageIcon original = new ImageIcon(url);

        // ancho deseado para que se vea prolijo en la ventana
        int ancho = 700;

        Image imgEscalada = original.getImage().getScaledInstance(
                ancho,
                -1, // alto automatico manteniendo proporcion
                Image.SCALE_SMOOTH
        );

        JLabel label = new JLabel(new ImageIcon(imgEscalada));

        JScrollPane scroll = new JScrollPane(label);
        scroll.setPreferredSize(new Dimension(750, 800));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JOptionPane.showMessageDialog(this, scroll, "Reglas", JOptionPane.PLAIN_MESSAGE);
    }




    public void setJugador(String nombre) {
        lblJugador.setText("Jugador: " + nombre);
    }

    public void agregarEvento(String msg) {
        areaEventos.append(msg + "\n");
    }

    public void limpiarEventos() {
        areaEventos.setText("");
    }

}

