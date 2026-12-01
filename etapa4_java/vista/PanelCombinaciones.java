package vista;

import modelo.Combinacion;
import modelo.Contratos;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.IntConsumer;

public class PanelCombinaciones extends JPanel
        implements Contratos.Observador {

    private final DefaultListModel<Combinacion> modeloLista;
    private final JList<Combinacion> lista;

    private List<Combinacion> combinaciones = List.of();

    private IntConsumer accionSeleccion;
    private boolean actualizando;

    public PanelCombinaciones() {

        setLayout(new BorderLayout());

        setBorder(BorderFactory.createTitledBorder(
            "Combinaciones disponibles"
        ));

        modeloLista = new DefaultListModel<>();
        lista = new JList<>(modeloLista);

        lista.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        DefaultListCellRenderer renderer =
            new DefaultListCellRenderer();

        lista.setCellRenderer(
            (componente, combinacion, indice, seleccionada, foco) -> {

                JLabel etiqueta = (JLabel)
                    renderer.getListCellRendererComponent(
                        componente,
                        combinacion,
                        indice,
                        seleccionada,
                        foco
                    );

                etiqueta.setText(textoCombinacion(combinacion));

                return etiqueta;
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

        JScrollPane desplazamiento = new JScrollPane(lista);

        desplazamiento.setPreferredSize(
            new Dimension(320, 250)
        );

        add(desplazamiento, BorderLayout.CENTER);
    }

    public void setAccionSeleccion(IntConsumer accion) {
        accionSeleccion = accion;
    }

    private String textoCombinacion(Combinacion combinacion) {

        String texto = "Combinación " + combinacion.getId();

        if (combinacion.isCumple()) {
            texto += " - Válida";
        } else {
            texto += " - Rechazada";

            String regla = combinacion.getReglaRechazo();
            String detalle = combinacion.getDetalleRechazo();

            if (regla != null && !regla.isBlank()) {
                texto += " - " + regla;
            }

            if (detalle != null && !detalle.isBlank()) {
                texto += ": " + detalle;
            }
        }

        return texto.replace('\n', ' ').replace('\r', ' ');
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