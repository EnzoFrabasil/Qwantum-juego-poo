package Vista.Gui;

import javax.swing.*;
import java.awt.*;

public class PanelPuntosPosibles extends JPanel {
    //constantes de colores
    private static final Color COLOR_VIOLETA = new Color(170, 140, 255);
    private static final Color COLOR_AZUL = new Color(120, 180, 255);
    private static final Color COLOR_ROJO = new Color(255, 140, 140);
    private static final Color COLOR_AMARILLO = new Color(255, 220, 120);
    //estadointerno del panel, cada etiqueta representa un color y su valor de puntos posibles
    private JLabel lblVioleta;
    private JLabel lblAzul;
    private JLabel lblRojo;
    private JLabel lblAmarillo;

    public PanelPuntosPosibles() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JLabel titulo = new JLabel("POSIBLES PUNTOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 14));
        add(titulo, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new GridLayout(4, 1, 8, 8)); //una columna y 4 filas
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblVioleta = crearCelda(COLOR_VIOLETA);
        lblAzul = crearCelda(COLOR_AZUL);
        lblRojo = crearCelda(COLOR_ROJO);
        lblAmarillo = crearCelda(COLOR_AMARILLO);

        contenido.add(lblVioleta);
        contenido.add(lblAzul);
        contenido.add(lblRojo);
        contenido.add(lblAmarillo);

        add(contenido, BorderLayout.CENTER);
    }

    private JLabel crearCelda(Color color) {
        JLabel lbl = new JLabel("-", SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(color);
        lbl.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        lbl.setPreferredSize(new Dimension(120, 35));
        return lbl;
    }
    //llamada desde la vista
    public void actualizarPuntos(int[][] arr) {
        for (int[] fila : arr) {
            int color = fila[0];
            int valor = fila[1];

            switch (color) {
                case 0 -> lblVioleta.setText(String.valueOf(valor));
                case 1 -> lblAzul.setText(String.valueOf(valor));
                case 2 -> lblRojo.setText(String.valueOf(valor));
                case 3 -> lblAmarillo.setText(String.valueOf(valor));
            }
        }
    }
}



