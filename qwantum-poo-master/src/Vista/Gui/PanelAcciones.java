package Vista.Gui;
import javax.swing.*;
import java.awt.*;

public class PanelAcciones extends JPanel {

    private JButton btnInsertar;
    private JButton btnPasar;
    private JButton btnFinalizar;
    private VistaJugadorGUI vista;

    public PanelAcciones() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));
        //botones
        btnInsertar = new JButton("Insertar");
        btnPasar = new JButton("Pasar");
        btnFinalizar = new JButton("Finalizar");

        add(btnInsertar);
        add(btnPasar);
        add(btnFinalizar);

        deshabilitarTodo(); //deshabilita los botones
    }

    public void setVista(VistaJugadorGUI vista) {
        this.vista = vista;

        btnInsertar.addActionListener(e -> {
            String s = JOptionPane.showInputDialog(this, "" +
                    "1-VIOLETA\n" +
                    "2-AZUL\n"+
                    "3-ROJO\n"+
                    "4-AMARILLO\n" +
                    "Color (1-4):");

            if (s == null) return;
            //insercion de color, se maneja la excepcion por si el numero no es valido
            try {
                vista.insertarColor(Integer.parseInt(s)); //llama a la vista
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Numero invalido");
            }
        });

        btnPasar.addActionListener(e -> vista.pasar());
        btnFinalizar.addActionListener(e -> vista.menuFinalizarPartida());
    }//guarda las referencias a la vista.

    // estados
    public void mostrarAccionesTurnoPrincipal() {
        btnInsertar.setEnabled(true);
        btnPasar.setEnabled(true);
        btnFinalizar.setEnabled(true);
    }

    public void mostrarOfertaRestos() {
        btnInsertar.setEnabled(true);
        btnPasar.setEnabled(true);
        btnFinalizar.setEnabled(false);
    }

    public void mostrarColorInvalido() {
        btnInsertar.setEnabled(true);
        btnPasar.setEnabled(true);
        btnFinalizar.setEnabled(false);
    }

    public void deshabilitarTodo() {
        btnInsertar.setEnabled(false);
        btnPasar.setEnabled(false);
        btnFinalizar.setEnabled(false);
    }//deshabilita los bootones
}



