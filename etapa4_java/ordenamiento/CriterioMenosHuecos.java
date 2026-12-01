package ordenamiento;

import modelo.Combinacion;


public final class CriterioMenosHuecos extends CriterioBase {

    public CriterioMenosHuecos() {
        super("Menos huecos entre clases");
    }

    @Override
    protected int compararMetrica(Combinacion a, Combinacion b) {
        return Long.compare(new MetricasHorario(a).getMinutosHuecos(),
                new MetricasHorario(b).getMinutosHuecos());
    }
}
