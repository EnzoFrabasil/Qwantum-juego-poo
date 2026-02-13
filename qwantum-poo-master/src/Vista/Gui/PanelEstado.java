package Vista.Gui;

import javax.swing.*;
import java.awt.*;

public class PanelEstado extends JPanel {
    //barra superior del juego, informacion de la ronda
    private JLabel lblJugador;
    private JLabel lblTirador;
    private JLabel lblTurno;
    private JLabel lblRonda;

    private String jugadorActual = "-";

    public PanelEstado() {
        setLayout(new GridLayout(1, 4, 10, 10)); //gridlayour 1 fila con 4 columnas
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        setBackground(new Color(230, 230, 230));

        lblJugador = crearLabel("Jugador: -");
        lblTirador = crearLabel("Tirador de la ronda: -");
        lblTurno   = crearLabel("Turno: -");
        lblRonda   = crearLabel("Ronda: -");

        add(lblJugador);
        add(lblTirador);
        add(lblTurno);
        add(lblRonda);
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        return lbl;
    }

    public void setJugador(String nombre) {
        jugadorActual = nombre;
        lblJugador.setText("Jugador: " + nombre);
    }

    public void setTirador(String nombre) {
        lblTirador.setText("Tirador de la ronda: " + nombre);
    }

    public void setTurno(String nombre) {
        lblTurno.setText("Turno: " + nombre);
    }

    public void setRonda(int ronda) {
        lblRonda.setText("Ronda: " + ronda);
    }

    public String getJugador() {
        return jugadorActual;
    }
}



