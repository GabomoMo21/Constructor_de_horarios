package ordenamiento;

import modelo.Combinacion;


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
