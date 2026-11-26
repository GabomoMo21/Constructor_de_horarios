package modelo;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Interfaces compartidas. No implementar logica aqui: cada integrante crea sus clases. */
public final class Contratos {
    private Contratos() { }

    /** Persona 1: Adapter que une resultados.json y catalogo_procesado.csv. */
    public interface FuenteDatos {
        List<Combinacion> cargar(Path resultadosJson, Path catalogoCsv) throws IOException;
    }

    /** Persona 2: Strategy. Implementar cuatro estrategias distintas. */
    public interface CriterioOrden extends Comparator<Combinacion> {
        String getNombre();
    }

    /** Estado inmutable que conocen las vistas (Observer). */
    public static final class EstadoVista {
        private final List<Combinacion> ordenadas;
        private final Combinacion seleccionada;
        private final String criterioActivo;

        public EstadoVista(List<Combinacion> ordenadas, Combinacion seleccionada,
                           String criterioActivo) {
            this.ordenadas = List.copyOf(Objects.requireNonNull(ordenadas));
            this.seleccionada = seleccionada; // null cuando no hay seleccion
            this.criterioActivo = Objects.requireNonNull(criterioActivo);
        }
        public List<Combinacion> getOrdenadas() { return ordenadas; }
        public Combinacion getSeleccionada() { return seleccionada; }
        public String getCriterioActivo() { return criterioActivo; }
    }

    /** Persona 3: vistas sincronizadas que reaccionan a cambios de estado. */
    public interface Observador {
        void actualizar(EstadoVista estado);
    }

    /** Persona 4: controlador de estado; el modelo no conoce Swing. */
    public interface EstadoAplicacion {
        EstadoVista getEstado();
        void agregarObservador(Observador observador);
        void quitarObservador(Observador observador);
        void cambiarCriterio(CriterioOrden criterio);
        void seleccionarCombinacion(int id);
    }
}
