package vista;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.util.List;

import modelo.Combinacion;
import modelo.Contratos;

public class VentanaPrincipal extends JFrame {

    private final PanelResumen panelResumen;
    private final PanelCombinaciones panelCombinaciones;
    private final PanelOrdenamiento panelOrdenamiento;
    private final PanelHorario panelHorario;

    public VentanaPrincipal() {

        setTitle("CEmestre - Constructor de horarios");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setIconImage(crearIcono());

        setLayout(new BorderLayout());

        panelResumen = new PanelResumen();
        panelCombinaciones = new PanelCombinaciones();
        panelOrdenamiento = new PanelOrdenamiento();
        panelHorario = new PanelHorario();

        add(panelResumen, BorderLayout.SOUTH);
        add(panelCombinaciones, BorderLayout.WEST);
        add(panelOrdenamiento, BorderLayout.NORTH);
        add(panelHorario, BorderLayout.CENTER);
    }

    private BufferedImage crearIcono() {

        BufferedImage icono = new BufferedImage(
            64, 64, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = icono.createGraphics();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(Color.WHITE);
        g.fillOval(3, 3, 58, 58);

        g.setColor(new Color(52, 73, 94));
        g.setStroke(new BasicStroke(5));
        g.drawOval(3, 3, 58, 58);

        g.drawLine(32, 8, 32, 13);
        g.drawLine(51, 32, 56, 32);
        g.drawLine(32, 51, 32, 56);
        g.drawLine(8, 32, 13, 32);

        g.drawLine(32, 32, 45, 40);
        g.drawLine(32, 32, 32, 11);

        g.fillOval(29, 29, 6, 6);

        g.dispose();

        return icono;
    }

    private static class CriterioPrueba
            implements Contratos.CriterioOrden {

        private final String nombre;

        public CriterioPrueba(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String getNombre() {
            return nombre;
        }

        @Override
        public int compare(Combinacion a, Combinacion b) {
            return 0;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            VentanaPrincipal ventana = new VentanaPrincipal();

            Combinacion combinacion1 = new Combinacion(
                1, 16, List.of(), true,
                null, null, null, null, null
            );

            Combinacion combinacion2 = new Combinacion(
                2, 18, List.of(), true,
                null, null, null, null, null
            );

            Combinacion combinacion3 = new Combinacion(
                3, 20, List.of(), false,
                "Límite por área",
                "Límite de créditos por área excedido.",
                null, null, null
            );

            List<Combinacion> combinaciones = List.of(
                combinacion1,
                combinacion2,
                combinacion3
            );

            List<Contratos.CriterioOrden> criterios = List.of(
                new CriterioPrueba("Menos días en el TEC"),
                new CriterioPrueba("Menos huecos entre clases"),
                new CriterioPrueba("Menor hora promedio de inicio"),
                new CriterioPrueba("Mayor cantidad de créditos")
            );

            ventana.panelOrdenamiento.setCriterios(criterios);

            class EstadoPrueba {

                private Combinacion seleccionada;

                private String criterioActivo =
                    criterios.get(0).getNombre();

                public void actualizarVistas() {

                    Contratos.EstadoVista estado =
                        new Contratos.EstadoVista(
                            combinaciones,
                            seleccionada,
                            criterioActivo
                        );

                    ventana.panelCombinaciones.actualizar(estado);
                    ventana.panelResumen.actualizar(estado);
                    ventana.panelOrdenamiento.actualizar(estado);
                }
            }

            EstadoPrueba prueba = new EstadoPrueba();

            ventana.panelCombinaciones.setAccionSeleccion(id -> {

                for (Combinacion combinacion : combinaciones) {

                    if (combinacion.getId() == id) {

                        prueba.seleccionada = combinacion;
                        prueba.actualizarVistas();

                        break;
                    }
                }
            });

            ventana.panelOrdenamiento.setAccionCriterio(criterio -> {

                prueba.criterioActivo = criterio.getNombre();

                System.out.println(
                    "Criterio seleccionado: " + criterio.getNombre()
                );

                prueba.actualizarVistas();
            });

            prueba.actualizarVistas();

            ventana.setVisible(true);
        });
    }
}