package ordenamiento;

import modelo.Combinacion;

/** Primero las combinaciones que requieren ir menos dias al TEC. */
public final class CriterioMenosDias extends CriterioBase {

    public CriterioMenosDias() {
        super("Menos dias en el TEC");
    }

    @Override
    protected int compararMetrica(Combinacion a, Combinacion b) {
        return Integer.compare(new MetricasHorario(a).getDiasEnTec(),
                new MetricasHorario(b).getDiasEnTec());
    }
}
