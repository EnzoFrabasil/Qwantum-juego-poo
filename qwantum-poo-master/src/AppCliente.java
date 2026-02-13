import Controlador.Controlador;
import Vista.Consola.VistaJugadorConsola;
import Vista.Gui.VistaJugadorGUI;
import Vista.IVista;
import ar.edu.unlu.rmimvc.cliente.Cliente;

import javax.swing.*;

public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> {
        try {
            //panel unico de configuracion
            JTextField puertoClienteField = new JTextField("9999");
            JTextField nombreJugadorField = new JTextField();

            String[] opcionesVista = {"Vista grafica", "Vista consola"};
            JComboBox<String> vistaCombo = new JComboBox<>(opcionesVista);

            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            panel.add(new JLabel("Puerto del cliente:"));
            panel.add(puertoClienteField);
            panel.add(Box.createVerticalStrut(10));

            panel.add(new JLabel("Nombre del jugador:"));
            panel.add(nombreJugadorField);
            panel.add(Box.createVerticalStrut(10));

            panel.add(new JLabel("Tipo de vista:"));
            panel.add(vistaCombo);

            int result = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Configuracion del cliente",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) return;

            int puertoCliente = Integer.parseInt(puertoClienteField.getText());
            String nombreJugador = nombreJugadorField.getText();

            //crear vista switch
            IVista vista;
            if (vistaCombo.getSelectedIndex() == 0) {
                vista = new VistaJugadorGUI();
            } else {
                vista = new VistaJugadorConsola();

            }

            //crear controlador
            Controlador controlador = new Controlador(vista);

            //enlazar vista - controlador
            vista.setControlador(controlador);
            vista.setNombreJugador(nombreJugador);

            //crear cliente RMI
            Cliente cliente = new Cliente(
                    "127.0.0.1",
                    puertoCliente,
                    "127.0.0.1",
                    8888
            );

            //iniciar RMI
            cliente.iniciar(controlador);

            //registrar jugador
            controlador.unirAlJuego(nombreJugador);

            //mostrar menu principal
            vista.mostrarMenuInicial(controlador.getMiJugadorId(), controlador);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Error al iniciar el cliente: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    });
}
