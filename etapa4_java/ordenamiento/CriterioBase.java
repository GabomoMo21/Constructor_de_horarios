package ordenamiento;

import java.util.Objects;

import modelo.Combinacion;
import modelo.Contratos.CriterioOrden;

/**
 * Base de la estrategia de ordenamiento (patron Strategy).
 *
 * Cada subclase solo define como comparar su metrica; esta clase fija el
 * desempate por id para que el orden sea total y siempre el mismo.
 * Ningun criterio modifica las combinaciones que compara.
 */
public abstract class CriterioBase implements CriterioOrden {
    private final String nombre;

    protected CriterioBase(String nombre) {
        this.nombre = Objects.requireNonNull(nombre);
    }

    @Override
    public final String getNombre() {
        return nombre;
    }

    /** Metodo plantilla: primero la metrica del criterio y luego el id. */
    @Override
    public final int compare(Combinacion a, Combinacion b) {
        int resultado = compararMetrica(a, b);
        if (resultado != 0) {
            return resultado;
        }
        return Integer.compare(a.getId(), b.getId());
    }

    /** Negativo si {@code a} debe ir antes que {@code b}; cero si empatan. */
    protected abstract int compararMetrica(Combinacion a, Combinacion b);

    @Override
    public String toString() {
        return nombre;
    }
}
