package modelo;

import java.util.List;
import java.util.Objects;

/** Curso-grupo enriquecido con nombre y horarios del catalogo de C. */
public final class Curso {
    private final String carrera;
    private final String codigo;
    private final String nombre;
    private final int grupo;
    private final int creditos;
    private final String area;
    private final List<Horario> horarios;

    public Curso(String carrera, String codigo, String nombre, int grupo,
                 int creditos, String area, List<Horario> horarios) {
        this.carrera = Objects.requireNonNull(carrera);
        this.codigo = Objects.requireNonNull(codigo);
        this.nombre = Objects.requireNonNull(nombre);
        this.area = Objects.requireNonNull(area);
        this.horarios = List.copyOf(horarios);
        if (grupo <= 0 || creditos < 0) throw new IllegalArgumentException("Grupo o creditos invalidos");
        this.grupo = grupo;
        this.creditos = creditos;
    }

    public String getCarrera() { return carrera; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getGrupo() { return grupo; }
    public int getCreditos() { return creditos; }
    public String getArea() { return area; }
    public List<Horario> getHorarios() { return horarios; }

    /** Clave de union entre el JSON de Prolog y el catalogo de C. */
    public String clave() { return carrera + "|" + codigo + "|" + grupo; }
}
