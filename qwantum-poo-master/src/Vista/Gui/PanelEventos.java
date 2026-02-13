package Vista.Gui;

import javax.swing.*;
import java.awt.*;

public class PanelEventos extends JPanel {
    //logs de eventos del juego, como acciones de los jugadores, resultados de dados, etc.
    private JTextArea area;

    public PanelEventos() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Eventos"));

        area = new JTextArea(15, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        add(new JScrollPane(area), BorderLayout.CENTER);
    }

    public void agregarEvento(String texto) {
        area.append(texto + "\n");
        area.setCaretPosition(area.getDocument().getLength());
    }

}

