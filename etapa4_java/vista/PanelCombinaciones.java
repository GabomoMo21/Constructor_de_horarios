package vista;

import modelo.Combinacion;
import modelo.Contratos;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.function.IntConsumer;

public class PanelCombinaciones extends JPanel
        implements Contratos.Observador {

    private static final int ANCHO_CELDA = 220;

    private final DefaultListModel<Combinacion> modeloLista;
    private final JList<Combinacion> lista;

    private List<Combinacion> combinaciones = List.of();

    private IntConsumer accionSeleccion;
    private boolean actualizando;

    public PanelCombinaciones() {

        setLayout(new BorderLayout());

        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                "Combinaciones disponibles"
            ),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        modeloLista = new DefaultListModel<>();
        lista = new JList<>(modeloLista);

        lista.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        lista.setFixedCellWidth(ANCHO_CELDA);
        lista.setToolTipText("");

        JTextArea renderer = new JTextArea();

        renderer.setLineWrap(true);
        renderer.setWrapStyleWord(true);
        renderer.setEditable(false);
        renderer.setOpaque(true);

        renderer.setBorder(
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        );

        lista.setCellRenderer(
            (componente, combinacion, indice, seleccionada, foco) -> {

                String texto = textoCombinacion(combinacion);

                renderer.setText(texto);
                renderer.setToolTipText(texto);

                renderer.setFont(
                    componente.getFont().deriveFont(Font.PLAIN)
                );

                if (seleccionada) {

                    renderer.setBackground(
                        componente.getSelectionBackground()
                    );

                    renderer.setForeground(
                        componente.getSelectionForeground()
                    );

                } else {

                    renderer.setBackground(
                        componente.getBackground()
                    );

                    renderer.setForeground(
                        componente.getForeground()
                    );
                }

                renderer.setSize(
                    ANCHO_CELDA,
                    Short.MAX_VALUE
                );

                return renderer;
            }
        );

        lista.addListSelectionListener(evento -> {

            if (!evento.getValueIsAdjusting() && !actualizando) {

                Combinacion seleccionada = lista.getSelectedValue();

                if (seleccionada != null && accionSeleccion != null) {
                    accionSeleccion.accept(seleccionada.getId());
                }
            }
        });

        JScrollPane desplazamiento = new JScrollPane(
            lista,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        desplazamiento.setPreferredSize(
            new Dimension(250, 250)
        );

        add(desplazamiento, BorderLayout.CENTER);
    }

    public void setAccionSeleccion(IntConsumer accion) {
        accionSeleccion = accion;
    }

    private String textoCombinacion(Combinacion combinacion) {

        String texto = "Combinación " + combinacion.getId();

        if (combinacion.isCumple()) {
            return texto + " - Válida";
        }

        texto += " - Rechazada";

        String regla = TextosVista.nombreRegla(combinacion.getReglaRechazo());
        String detalle = combinacion.getDetalleRechazo();

        boolean tieneRegla =
            regla != null && !regla.isBlank();

        boolean tieneDetalle =
            detalle != null && !detalle.isBlank();

        if (tieneRegla) {
            texto += "\n" + regla;
        }

        if (tieneDetalle) {
            texto += "\n" + detalle;
        }

        if (!tieneRegla && !tieneDetalle) {
            texto += "\nSin razón especificada";
        }

        return texto;
    }

    @Override
    public void actualizar(Contratos.EstadoVista estadoVista) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(estadoVista));
            return;
        }

        actualizando = true;

        try {

            if (!combinaciones.equals(estadoVista.getOrdenadas())) {

                combinaciones = estadoVista.getOrdenadas();

                modeloLista.clear();

                for (Combinacion combinacion : combinaciones) {
                    modeloLista.addElement(combinacion);
                }
            }

            Combinacion seleccionada = estadoVista.getSeleccionada();

            lista.clearSelection();

            if (seleccionada != null) {

                for (int i = 0; i < modeloLista.getSize(); i++) {

                    if (modeloLista.getElementAt(i).getId()
                            == seleccionada.getId()) {

                        lista.setSelectedIndex(i);
                        lista.ensureIndexIsVisible(i);
                        break;
                    }
                }
            }

        } finally {
            actualizando = false;
        }
    }
}