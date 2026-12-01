package ordenamiento;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import modelo.Combinacion;
import modelo.Curso;
import modelo.Horario;

/**
 * Metricas de una combinacion calculadas a partir de sus bloques horarios.
 * Se calculan una vez al construir el objeto y no modifican la combinacion.
 */
public final class MetricasHorario {
    private final int diasEnTec;

    public MetricasHorario(Combinacion combinacion) {
        Map<DayOfWeek, List<Horario>> porDia = agruparPorDia(Objects.requireNonNull(combinacion));
        this.diasEnTec = porDia.size();
    }

    /** Cantidad de dias distintos de la semana con al menos una clase. */
    public int getDiasEnTec() {
        return diasEnTec;
    }

    private static Map<DayOfWeek, List<Horario>> agruparPorDia(Combinacion combinacion) {
        Map<DayOfWeek, List<Horario>> porDia = new EnumMap<>(DayOfWeek.class);
        for (Curso curso : combinacion.getCursos()) {
            for (Horario bloque : curso.getHorarios()) {
                porDia.computeIfAbsent(bloque.getDia(), d -> new ArrayList<>()).add(bloque);
            }
        }
        return porDia;
    }
}
