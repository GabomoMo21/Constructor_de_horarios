package ordenamiento;

import java.util.OptionalDouble;

import modelo.Combinacion;

/**
 * Primero las combinaciones cuya primera clase de cada dia empieza, en
 * promedio, mas temprano. Las combinaciones sin bloques horarios van al final.
 */
public final class CriterioInicioPromedio extends CriterioBase {

    public CriterioInicioPromedio() {
        super("Menor hora promedio de inicio");
    }

    @Override
    protected int compararMetrica(Combinacion a, Combinacion b) {
        return Double.compare(valor(a), valor(b));
    }

    private static double valor(Combinacion combinacion) {
        OptionalDouble promedio = new MetricasHorario(combinacion).getInicioPromedio();
        return promedio.orElse(Double.POSITIVE_INFINITY);
    }
}
