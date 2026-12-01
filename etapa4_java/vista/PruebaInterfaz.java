package vista;

import modelo.Combinacion;
import modelo.Contratos;
import modelo.Curso;
import modelo.Horario;

import javax.swing.SwingUtilities;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

public class PruebaInterfaz {

    private static class CriterioPrueba
            implements Contratos.CriterioOrden {

        private final String nombre;
        private final Comparator<Combinacion> comparador;

        public CriterioPrueba(
                String nombre,
                Comparator<Combinacion> comparador) {

            this.nombre = nombre;
            this.comparador = comparador;
        }

        @Override
        public String getNombre() {
            return nombre;
        }

        @Override
        public int compare(Combinacion a, Combinacion b) {
            return comparador.compare(a, b);
        }
    }

    private static class EstadoPrueba
            implements Contratos.EstadoAplicacion {

        private final List<Combinacion> combinaciones;

        private final List<Contratos.Observador> observadores =
            new ArrayList<>();

        private Contratos.EstadoVista estado;

        public EstadoPrueba(
                List<Combinacion> combinaciones,
                Contratos.CriterioOrden criterio) {

            this.combinaciones = List.copyOf(combinaciones);

            cambiarCriterio(criterio);
        }

        @Override
        public Contratos.EstadoVista getEstado() {
            return estado;
        }

        @Override
        public void agregarObservador(
                Contratos.Observador observador) {

            observadores.add(observador);
        }

        @Override
        public void quitarObservador(
                Contratos.Observador observador) {

            observadores.remove(observador);
        }

        private void notificar() {

            for (Contratos.Observador observador : observadores) {
                observador.actualizar(estado);
            }
        }

        @Override
        public void cambiarCriterio(
                Contratos.CriterioOrden criterio) {

            List<Combinacion> ordenadas =
                new ArrayList<>(combinaciones);

            ordenadas.sort(criterio);

            Combinacion seleccionada = estado == null
                ? null
                : estado.getSeleccionada();

            estado = new Contratos.EstadoVista(
                ordenadas,
                seleccionada,
                criterio.getNombre()
            );

            System.out.println(
                "Criterio seleccionado: " + criterio.getNombre()
            );

            notificar();
        }

        @Override
        public void seleccionarCombinacion(int id) {

            for (Combinacion combinacion : combinaciones) {

                if (combinacion.getId() == id) {

                    estado = new Contratos.EstadoVista(
                        estado.getOrdenadas(),
                        combinacion,
                        estado.getCriterioActivo()
                    );

                    System.out.println(
                        "Combinación seleccionada: " + id
                    );

                    notificar();
                    break;
                }
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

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

                new CriterioPrueba(
                    "Menos días en el TEC",
                    (a, b) -> 0
                ),

                new CriterioPrueba(
                    "Menos huecos entre clases",
                    (a, b) -> 0
                ),

                new CriterioPrueba(
                    "Menor hora promedio de inicio",
                    (a, b) -> 0
                ),

                new CriterioPrueba(
                    "Mayor cantidad de créditos",
                    (a, b) -> Integer.compare(
                        b.getCreditosTotales(),
                        a.getCreditosTotales()
                    )
                )
            );

            EstadoPrueba controlador = new EstadoPrueba(
                combinaciones,
                criterios.get(0)
            );

            VentanaPrincipal ventana = new VentanaPrincipal(
                controlador,
                criterios
            );

            ventana.setVisible(true);
        });
    }
}