package ordenamiento;

import modelo.Combinacion;


public final class CriterioMasCreditos extends CriterioBase {

    public CriterioMasCreditos() {
        super("Mayor cantidad de creditos");
    }

    @Override
    protected int compararMetrica(Combinacion a, Combinacion b) {
        return Integer.compare(b.getCreditosTotales(), a.getCreditosTotales());
    }
}
