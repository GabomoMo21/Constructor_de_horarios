package vista;

import modelo.Contratos;

import javax.swing.*;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;

public class PanelOrdenamiento extends JPanel
        implements Contratos.Observador {

    private final JComboBox<Contratos.CriterioOrden> selector;

    private Consumer<Contratos.CriterioOrden> accionCriterio;

    private boolean actualizando;

    public PanelOrdenamiento() {

        setLayout(new FlowLayout(FlowLayout.LEFT));

        selector = new JComboBox<>();

        DefaultListCellRenderer renderer =
            new DefaultListCellRenderer();

        selector.setRenderer(
            (lista, criterio, indice, seleccionado, foco) -> {

                JLabel etiqueta = (JLabel)
                    renderer.getListCellRendererComponent(
                        lista,
                        criterio,
                        indice,
                        seleccionado,
                        foco
                    );

                etiqueta.setText(
                    criterio == null ? "" : criterio.getNombre()
                );

                return etiqueta;
            }
        );

        selector.addActionListener(evento -> {

            if (!actualizando && accionCriterio != null) {

                Contratos.CriterioOrden criterio =
                    (Contratos.CriterioOrden)
                        selector.getSelectedItem();

                if (criterio != null) {
                    accionCriterio.accept(criterio);
                }
            }
        });

        add(new JLabel("Ordenar por:"));
        add(selector);
    }

    public void setCriterios(
            List<Contratos.CriterioOrden> criterios) {

        actualizando = true;

        try {

            selector.removeAllItems();

            for (Contratos.CriterioOrden criterio : criterios) {
                selector.addItem(criterio);
            }

            selector.setSelectedIndex(-1);

        } finally {
            actualizando = false;
        }
    }

    public void setAccionCriterio(
            Consumer<Contratos.CriterioOrden> accion) {

        accionCriterio = accion;
    }

    @Override
    public void actualizar(Contratos.EstadoVista estadoVista) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(estadoVista));
            return;
        }

        actualizando = true;

        try {

            selector.setSelectedIndex(-1);

            for (int i = 0; i < selector.getItemCount(); i++) {

                Contratos.CriterioOrden criterio =
                    selector.getItemAt(i);

                if (criterio.getNombre().equals(
                        estadoVista.getCriterioActivo())) {

                    selector.setSelectedIndex(i);
                    break;
                }
            }

        } finally {
            actualizando = false;
        }
    }
}