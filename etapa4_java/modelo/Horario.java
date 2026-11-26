package modelo;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

/** Un bloque real de clase en un dia y rango horario. */
public final class Horario {
    private final DayOfWeek dia;
    private final LocalTime inicio;
    private final LocalTime fin;

    public Horario(DayOfWeek dia, LocalTime inicio, LocalTime fin) {
        this.dia = Objects.requireNonNull(dia);
        this.inicio = Objects.requireNonNull(inicio);
        this.fin = Objects.requireNonNull(fin);
        if (!inicio.isBefore(fin)) throw new IllegalArgumentException("Horario invalido");
    }

    public DayOfWeek getDia() { return dia; }
    public LocalTime getInicio() { return inicio; }
    public LocalTime getFin() { return fin; }
}
