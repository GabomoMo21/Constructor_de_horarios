package ordenamiento;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;

import modelo.Combinacion;
import modelo.Curso;
import modelo.Horario;

/**
 * Metricas de una combinacion calculadas a partir de sus bloques horarios.
 * Se calculan una vez al construir el objeto y no modifican la combinacion.
 */
public final class MetricasHorario {
    private final int diasEnTec;
    private final long minutosHuecos;
    private final OptionalDouble inicioPromedio;

    public MetricasHorario(Combinacion combinacion) {
        Map<DayOfWeek, List<Horario>> porDia = agruparPorDia(Objects.requireNonNull(combinacion));
        this.diasEnTec = porDia.size();
        this.minutosHuecos = sumarHuecos(porDia);
        this.inicioPromedio = promediarPrimerInicio(porDia);
    }

    /**
     * Promedio, en minutos desde 00:00, de la primera clase de cada dia asistido.
     * Vacio si la combinacion no tiene bloques horarios.
     */
    public OptionalDouble getInicioPromedio() {
        return inicioPromedio;
    }

    private static OptionalDouble promediarPrimerInicio(Map<DayOfWeek, List<Horario>> porDia) {
        return porDia.values().stream()
                .mapToInt(bloques -> bloques.stream()
                        .map(Horario::getInicio)
                        .min(Comparator.naturalOrder())
                        .orElseThrow()
                        .toSecondOfDay() / 60)
                .average();
    }

    /** Cantidad de dias distintos de la semana con al menos una clase. */
    public int getDiasEnTec() {
        return diasEnTec;
    }

    /** Minutos libres entre clases de un mismo dia, sumados en toda la semana. */
    public long getMinutosHuecos() {
        return minutosHuecos;
    }

    /**
     * Por cada dia ordena los bloques por inicio y suma el espacio entre el fin
     * mas tardio visto hasta el momento y el inicio del siguiente bloque.
     * Los bloques contiguos no generan hueco.
     */
    private static long sumarHuecos(Map<DayOfWeek, List<Horario>> porDia) {
        long total = 0;
        for (List<Horario> bloques : porDia.values()) {
            List<Horario> ordenados = new ArrayList<>(bloques);
            ordenados.sort(Comparator.comparing(Horario::getInicio));
            LocalTime finAcumulado = ordenados.get(0).getFin();
            for (Horario bloque : ordenados.subList(1, ordenados.size())) {
                if (bloque.getInicio().isAfter(finAcumulado)) {
                    total += Duration.between(finAcumulado, bloque.getInicio()).toMinutes();
                }
                if (bloque.getFin().isAfter(finAcumulado)) {
                    finAcumulado = bloque.getFin();
                }
            }
        }
        return total;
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
