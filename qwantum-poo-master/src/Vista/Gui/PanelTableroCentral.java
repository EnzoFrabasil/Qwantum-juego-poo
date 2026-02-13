package Vista.Gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;


public class PanelTableroCentral extends JPanel {

    private static final Color COLOR_VIOLETA = new Color(170, 140, 255);
    private static final Color COLOR_AZUL = new Color(120, 180, 255);
    private static final Color COLOR_ROJO = new Color(255, 140, 140);
    private static final Color COLOR_AMARILLO = new Color(255, 220, 120);
    private static final Color COLOR_FALTAS = new Color(220, 220, 220);
    private static final Color COLOR_RESULTADO_FINAL = new Color(150, 255, 150);

    private JLabel[][] celdasColores = new JLabel[4][6];
    private JLabel[] celdasResultados = new JLabel[6];
    private JLabel[] celdasFaltas = new JLabel[5];
    private JLabel lblResultadoFinal;

    public PanelTableroCentral() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(crearTablero(), BorderLayout.CENTER);
    }

    private JPanel crearTablero() {

        // nombres a izquierda
        JPanel nombres = new JPanel(new GridLayout(5, 1, 8, 8));
        String[] filas = {"VIOLETA", "AZUL", "ROJO", "AMARILLO", "RESULTADOS"};

        for (String f : filas) {
            JLabel lbl = new JLabel(f, SwingConstants.CENTER);
            nombres.add(lbl);
        }

        // celdas del centro
        JPanel celdas = new JPanel(new GridLayout(5, 6, 8, 8));

        for (int fila = 0; fila < 5; fila++) {
            for (int col = 0; col < 6; col++) {

                JLabel celda = crearCelda();

                if (fila < 4) {
                    switch (fila) {
                        case 0 -> celda.setBackground(COLOR_VIOLETA);
                        case 1 -> celda.setBackground(COLOR_AZUL);
                        case 2 -> celda.setBackground(COLOR_ROJO);
                        case 3 -> celda.setBackground(COLOR_AMARILLO);
                    }
                    celdasColores[fila][col] = celda;
                } else {
                    celdasResultados[col] = celda;
                }

                celdas.add(celda);
            }
        }

        // faltas
        JPanel faltas = new JPanel(new GridLayout(5, 1, 5, 5));
        faltas.setBorder(BorderFactory.createTitledBorder("FALTAS"));

        for (int i = 0; i < 5; i++) {
            JLabel f = crearCelda();
            f.setBackground(COLOR_FALTAS);
            celdasFaltas[i] = f;
            faltas.add(f);
        }

        // puntaje total
        JPanel total = new JPanel(new BorderLayout());
        total.setBorder(BorderFactory.createTitledBorder("TOTAL"));

        lblResultadoFinal = crearCelda();
        lblResultadoFinal.setBackground(COLOR_RESULTADO_FINAL);
        lblResultadoFinal.setFont(new Font("Arial", Font.BOLD, 16));
        total.add(lblResultadoFinal, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.add(celdas, BorderLayout.CENTER);
        centro.add(nombres, BorderLayout.WEST);

        JPanel derecha = new JPanel(new BorderLayout(5, 5));
        derecha.add(faltas, BorderLayout.CENTER);
        derecha.add(total, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(centro, BorderLayout.CENTER);
        root.add(derecha, BorderLayout.EAST);

        return root;
    }

    private JLabel crearCelda() {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        lbl.setPreferredSize(new Dimension(45, 35));
        lbl.setOpaque(true);
        lbl.setBackground(Color.WHITE);
        return lbl;
    }

    public void actualizarTablero(Object tablasObj) {
        @SuppressWarnings("unchecked")
        List<int[]> tablas = (List<int[]>) tablasObj;

        // 4 filas de colores
        for (int i = 0; i < 4; i++) {
            int[] fila = tablas.get(i);
            for (int j = 0; j < fila.length; j++) {
                int valor = fila[j];
                celdasColores[i][j].setText(
                        valor == 0 ? "" : String.valueOf(valor)
                );
            }
        }

        // resultados
        int[] res = tablas.get(4);
        for (int i = 0; i < res.length; i++) {
            celdasResultados[i].setText(
                    res[i] == 0 ? "" : String.valueOf(res[i])
            );
        }

        // faltas
        int[] f = tablas.get(5);
        for (int i = 0; i < f.length; i++) {
            celdasFaltas[i].setText(f[i] == 1 ? String.valueOf(-(i + 1)) : "");
        }

        // total (resultados - faltas)
        int sumaResultados = 0;
        for (int v : res) {
            if (v != 0) sumaResultados += v;
        }

        int nFaltas = 0;
        for (int v : f) {
            if (v != 0) nFaltas++;
        }

        int penalizacion = - (nFaltas * (nFaltas + 1)) / 2;
        int total = sumaResultados + penalizacion;

        lblResultadoFinal.setText(String.valueOf(total));
    }
}

