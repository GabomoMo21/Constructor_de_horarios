package vista;

import modelo.Combinacion;
import modelo.Contratos;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class PanelResumen extends JPanel
        implements Contratos.Observador {

    private final JLabel identificador;
    private final JLabel creditos;
    private final JLabel estado;
    private final JTextArea razon;

    public PanelResumen() {

        setLayout(new BorderLayout(20, 5));

        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                "Resumen de la combinación"
            ),
            BorderFactory.createEmptyBorder(5, 8, 8, 8)
        ));

        identificador = new JLabel("-");
        creditos = new JLabel("-");
        estado = new JLabel("Sin selección");

        JPanel informacion = new JPanel(
            new GridLayout(3, 2, 8, 5)
        );

        informacion.add(new JLabel("Combinación:"));
        informacion.add(identificador);

        informacion.add(new JLabel("Créditos totales:"));
        informacion.add(creditos);

        informacion.add(new JLabel("Estado:"));
        informacion.add(estado);

        razon = new JTextArea(3, 30);
        razon.setEditable(false);
        razon.setLineWrap(true);
        razon.setWrapStyleWord(true);
        razon.setFont(UIManager.getFont("Label.font"));

        JPanel panelRazon = new JPanel(
            new BorderLayout(0, 4)
        );

        panelRazon.add(
            new JLabel("Razón de rechazo:"),
            BorderLayout.NORTH
        );

        panelRazon.add(
            new JScrollPane(razon),
            BorderLayout.CENTER
        );

        add(informacion, BorderLayout.WEST);
        add(panelRazon, BorderLayout.CENTER);
    }

    @Override
    public void actualizar(Contratos.EstadoVista estadoVista) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(estadoVista));
            return;
        }

        Combinacion combinacion = estadoVista.getSeleccionada();

        if (combinacion == null) {
            identificador.setText("-");
            creditos.setText("-");
            estado.setText("Sin selección");
            razon.setText("");
            return;
        }

        identificador.setText(
            String.valueOf(combinacion.getId())
        );

        creditos.setText(
            String.valueOf(combinacion.getCreditosTotales())
        );

        if (combinacion.isCumple()) {

            estado.setText("Válida");
            razon.setText("Ninguna");

        } else {

            estado.setText("Rechazada");

            String regla = TextosVista.nombreRegla(combinacion.getReglaRechazo());
            String detalle = combinacion.getDetalleRechazo();

            String mensaje = "";

            if (regla != null && !regla.isBlank()) {
                mensaje = regla;
            }

            if (detalle != null && !detalle.isBlank()) {

                if (!mensaje.isEmpty()) {
                    mensaje += "\n";
                }

                mensaje += detalle;
            }

            razon.setText(mensaje.isEmpty()
                ? "Sin razón especificada"
                : mensaje);
        }

        razon.setCaretPosition(0);
    }
}