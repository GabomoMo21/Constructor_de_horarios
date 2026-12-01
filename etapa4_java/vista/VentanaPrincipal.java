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
import java.time.DayOfWeek;
import java.time.LocalTime;

import modelo.Combinacion;
import modelo.Contratos;
import modelo.Curso;
import modelo.Horario;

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

            Curso paradigmas1 = new Curso(
                "Ingeniería en Computadores",
                "CE1106",
                "Paradigmas de Programación",
                1,
                3,
                "Computación",
                List.of(
                    new Horario(
                        DayOfWeek.MONDAY,
                        LocalTime.of(7, 30),
                        LocalTime.of(9, 20)
                    ),
                    new Horario(
                        DayOfWeek.WEDNESDAY,
                        LocalTime.of(7, 30),
                        LocalTime.of(9, 20)
                    )
                )
            );

            Curso paradigmas2 = new Curso(
                "Ingeniería en Computadores",
                "CE1106",
                "Paradigmas de Programación",
                2,
                3,
                "Computación",
                List.of(
                    new Horario(
                        DayOfWeek.MONDAY,
                        LocalTime.of(12, 30),
                        LocalTime.of(14, 20)
                    ),
                    new Horario(
                        DayOfWeek.WEDNESDAY,
                        LocalTime.of(12, 30),
                        LocalTime.of(14, 20)
                    )
                )
            );

            Curso ecuaciones = new Curso(
                "Ingeniería en Computadores",
                "MA2105",
                "Ecuaciones Diferenciales",
                2,
                4,
                "Matemática",
                List.of(
                    new Horario(
                        DayOfWeek.TUESDAY,
                        LocalTime.of(10, 30),
                        LocalTime.of(12, 20)
                    ),
                    new Horario(
                        DayOfWeek.THURSDAY,
                        LocalTime.of(10, 30),
                        LocalTime.of(12, 20)
                    )
                )
            );

            Curso circuitos = new Curso(
                "Ingeniería en Computadores",
                "CE2103",
                "Circuitos Eléctricos",
                1,
                3,
                "Electrónica",
                List.of(
                    new Horario(
                        DayOfWeek.FRIDAY,
                        LocalTime.of(8, 30),
                        LocalTime.of(10, 20)
                    )
                )
            );

            Combinacion combinacion1 = new Combinacion(
                1, 3, List.of(paradigmas1), true,
                null, null, null, null, null
            );

            Combinacion combinacion2 = new Combinacion(
                2, 7, List.of(paradigmas2, ecuaciones), true,
                null, null, null, null, null
            );

            Combinacion combinacion3 = new Combinacion(
                3, 10,
                List.of(paradigmas1, ecuaciones, circuitos),
                false,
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
                    ventana.panelHorario.actualizar(estado);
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