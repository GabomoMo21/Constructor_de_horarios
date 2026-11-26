package modelo;

import java.util.List;
import java.util.Objects;

/** Resultado de Prolog con cursos enriquecidos para presentacion. */
public final class Combinacion {
    private final int id;
    private final int creditosTotales;
    private final List<Curso> cursos;
    private final boolean cumple;
    private final String reglaRechazo;
    private final String detalleRechazo;
    private final String cursoAQuitarCodigo;
    private final String cursoAQuitarCarrera;
    private final Integer cursoAQuitarGrupo;

    public Combinacion(int id, int creditosTotales, List<Curso> cursos, boolean cumple,
                       String reglaRechazo, String detalleRechazo,
                       String cursoAQuitarCodigo, String cursoAQuitarCarrera,
                       Integer cursoAQuitarGrupo) {
        if (id <= 0 || creditosTotales < 0) throw new IllegalArgumentException("Datos invalidos");
        this.id = id;
        this.creditosTotales = creditosTotales;
        this.cursos = List.copyOf(Objects.requireNonNull(cursos));
        this.cumple = cumple;
        this.reglaRechazo = reglaRechazo;
        this.detalleRechazo = detalleRechazo;
        this.cursoAQuitarCodigo = cursoAQuitarCodigo;
        this.cursoAQuitarCarrera = cursoAQuitarCarrera;
        this.cursoAQuitarGrupo = cursoAQuitarGrupo;
    }

    public int getId() { return id; }
    public int getCreditosTotales() { return creditosTotales; }
    public List<Curso> getCursos() { return cursos; }
    public boolean isCumple() { return cumple; }
    public String getReglaRechazo() { return reglaRechazo; }
    public String getDetalleRechazo() { return detalleRechazo; }
    public String getCursoAQuitarCodigo() { return cursoAQuitarCodigo; }
    public String getCursoAQuitarCarrera() { return cursoAQuitarCarrera; }
    public Integer getCursoAQuitarGrupo() { return cursoAQuitarGrupo; }
}
