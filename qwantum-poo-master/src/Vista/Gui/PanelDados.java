package Vista.Gui;

import javax.swing.*;
import java.awt.*;

public class PanelDados extends JPanel {
        //constantes de colores
        private static final Color COLOR_VIOLETA = new Color(170, 140, 255);
        private static final Color COLOR_AZUL = new Color(120, 180, 255);
        private static final Color COLOR_ROJO = new Color(255, 140, 140);
        private static final Color COLOR_AMARILLO = new Color(255, 220, 120);
        private static final Color COLOR_BLANCO = new Color(255, 255, 255, 255);

        private JLabel[] dados = new JLabel[7]; //estado interno del panel

        public PanelDados() {
            setLayout(new BorderLayout(5, 5));
            setBorder(BorderFactory.createLineBorder(Color.GRAY));

            JLabel titulo = new JLabel("DADOS", SwingConstants.CENTER);
            titulo.setFont(new Font("Arial", Font.BOLD, 14));
            add(titulo, BorderLayout.NORTH);

            //grilla de dados
            JPanel grilla = new JPanel(new GridLayout(3, 3, 5, 5));
            grilla.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // crea dados 1 a 6
            for (int i = 0; i < 6; i++) {
                dados[i] = crearDado();
                grilla.add(dados[i]);
            }
            grilla.add(new JLabel(""));

            // crea el dado 7 (blanco)
            dados[6] = crearDado();
            dados[6].setBackground(COLOR_BLANCO);
            grilla.add(dados[6]);

            add(grilla, BorderLayout.CENTER);
        }

        private JLabel crearDado() {
            JLabel lbl = new JLabel("-", SwingConstants.CENTER); //dado sin valor
            lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            lbl.setFont(new Font("Arial", Font.BOLD, 16));
            lbl.setPreferredSize(new Dimension(45, 35));
            return lbl;
        }

        /**
         * indice: 0 a 6
         * valor: numero del dado
         * color: 0=VIOLETA, 1=AZUL, 2=ROJO, 3=AMARILLO
         */
        public void setDado(int indice, int valor, int color) {
            if (indice < 0 || indice > 6) return;

            JLabel lbl = dados[indice]; //muestra el valor del dado
            lbl.setText(String.valueOf(valor));

            // asegura que el dado blanco tenga un fondo blanco
            if (indice == 6) {
                lbl.setBackground(COLOR_BLANCO);
                return;
            }

            // Asignacion de colores segun el valor de "color"
            switch (color) {
                case 0 -> lbl.setBackground(COLOR_VIOLETA);
                case 1 -> lbl.setBackground(COLOR_AZUL);
                case 2 -> lbl.setBackground(COLOR_ROJO);
                case 3 -> lbl.setBackground(COLOR_AMARILLO);
            }
        } //ACTUALIZA UN DADO PUNTUAL

        public void limpiarDados() {
            for (int i = 0; i < 7; i++) {
                dados[i].setText("-");
                dados[i].setBackground(i == 6 ? COLOR_BLANCO : Color.LIGHT_GRAY);
            }
        } //resetea los dados

        public void actualizarDados(int[][] tirada) {
            for (int i = 0; i < tirada.length && i < dados.length; i++) {
                dados[i].setText(String.valueOf(tirada[i][1]));

                // Asignar el color dependiendo del dado
                int color = tirada[i][0]; // primer valor es el color
                setDado(i, tirada[i][1], color); // actualiza el dado con el valor y el color
            }
        } //recibe una tirada y actualiza TODOS los dados de una vez
}

