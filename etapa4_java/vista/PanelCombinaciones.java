package vista;

import modelo.Combinacion;
import modelo.Contratos;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Color;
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

        JPanel renderer = new JPanel(new BorderLayout(0, 5));
        renderer.setOpaque(true);
        renderer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0,
                new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JLabel titulo = new JLabel();
        JTextArea regla = crearTexto();
        JTextArea detalle = crearTexto();

        JPanel motivo = new JPanel(new BorderLayout(0, 3));
        motivo.setOpaque(false);
        motivo.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        motivo.add(regla, BorderLayout.NORTH);
        motivo.add(detalle, BorderLayout.CENTER);

        renderer.add(titulo, BorderLayout.NORTH);
        renderer.add(motivo, BorderLayout.CENTER);

        lista.setCellRenderer(
            (componente, combinacion, indice, seleccionada, foco) -> {

                titulo.setText("Combinación " + combinacion.getId()
                    + (combinacion.isCumple() ? " - Válida" : " - Rechazada"));

                Font fuente = componente.getFont().deriveFont(Font.PLAIN);
                titulo.setFont(fuente.deriveFont(Font.BOLD));
                regla.setFont(fuente);
                detalle.setFont(fuente);

                String nombreRegla = TextosVista.nombreRegla(
                    combinacion.getReglaRechazo());
                String explicacion = combinacion.getDetalleRechazo();
                boolean tieneRegla = nombreRegla != null && !nombreRegla.isBlank();
                boolean tieneDetalle = explicacion != null && !explicacion.isBlank();

                if (!tieneRegla && !tieneDetalle) {
                    explicacion = "Sin razón especificada";
                    tieneDetalle = true;
                }

                motivo.setVisible(!combinacion.isCumple());
                regla.setVisible(!combinacion.isCumple() && tieneRegla);
                detalle.setVisible(!combinacion.isCumple() && tieneDetalle);

                ajustarTexto(regla, tieneRegla ? nombreRegla : "");
                ajustarTexto(detalle, tieneDetalle ? explicacion : "");

                Color fondo = seleccionada
                    ? componente.getSelectionBackground()
                    : componente.getBackground();
                Color texto = seleccionada
                    ? componente.getSelectionForeground()
                    : componente.getForeground();

                renderer.setBackground(fondo);
                titulo.setForeground(texto);
                regla.setForeground(texto);
                detalle.setForeground(texto);
                renderer.setToolTipText(textoCombinacion(combinacion));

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

    private JTextArea crearTexto() {
        JTextArea texto = new JTextArea();
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setEditable(false);
        texto.setOpaque(false);
        texto.setBorder(BorderFactory.createEmptyBorder());
        return texto;
    }

    private void ajustarTexto(JTextArea texto, String contenido) {
        int ancho = ANCHO_CELDA - 20;
        texto.setText(contenido);
        texto.setPreferredSize(null);
        texto.setSize(ancho, Short.MAX_VALUE);
        texto.setPreferredSize(new Dimension(ancho, texto.getPreferredSize().height));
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