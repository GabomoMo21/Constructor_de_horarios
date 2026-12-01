package ordenamiento;

import modelo.Combinacion;

/**
 * Criterio elegido por el grupo: primero las combinaciones con mas creditos.
 * Usa el total que reporta Prolog, sin recalcularlo.
 */
public final class CriterioMasCreditos extends CriterioBase {

    public CriterioMasCreditos() {
        super("Mayor cantidad de creditos");
    }

    @Override
    protected int compararMetrica(Combinacion a, Combinacion b) {
        return Integer.compare(b.getCreditosTotales(), a.getCreditosTotales());
    }
}
