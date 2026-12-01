package pruebas;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import modelo.Combinacion;
import modelo.Curso;
import modelo.Horario;
import ordenamiento.CriterioBase;

/**
 * Pruebas de los criterios de orden, sin dependencias externas.
 * Ejecutar: java -cp <clases> pruebas.PruebasOrdenamiento
 */
public final class PruebasOrdenamiento {
    private static int aprobadas = 0;
    private static final List<String> fallidas = new ArrayList<>();

    private PruebasOrdenamiento() { }

    public static void main(String[] args) {
        ejecutar("desempate por id cuando la metrica empata", PruebasOrdenamiento::desempatePorId);
        ejecutar("la metrica decide antes que el id", PruebasOrdenamiento::metricaAntesQueId);

        System.out.println(aprobadas + " pruebas aprobadas, " + fallidas.size() + " fallidas");
        for (String falla : fallidas) {
            System.out.println("  FALLA: " + falla);
        }
        if (!fallidas.isEmpty()) {
            System.exit(1);
        }
    }

    // ---- CriterioBase ----

    /** Criterio de prueba cuya metrica siempre empata. */
    private static final class CriterioConstante extends CriterioBase {
        CriterioConstante() { super("Constante"); }
        @Override
        protected int compararMetrica(Combinacion a, Combinacion b) { return 0; }
    }

    /** Criterio de prueba que ordena por creditos ascendentes. */
    private static final class CriterioCreditosAsc extends CriterioBase {
        CriterioCreditosAsc() { super("Creditos asc"); }
        @Override
        protected int compararMetrica(Combinacion a, Combinacion b) {
            return Integer.compare(a.getCreditosTotales(), b.getCreditosTotales());
        }
    }

    private static void desempatePorId() {
        CriterioBase criterio = new CriterioConstante();
        Combinacion c1 = combinacion(1, 3);
        Combinacion c2 = combinacion(2, 3);
        afirmar(criterio.compare(c1, c2) < 0, "id 1 debe ir antes que id 2");
        afirmar(criterio.compare(c2, c1) > 0, "id 2 debe ir despues que id 1");
        afirmar(criterio.compare(c1, c1) == 0, "una combinacion empata consigo misma");
        afirmarOrden(criterio, List.of(c2, c1), List.of(1, 2));
    }

    private static void metricaAntesQueId() {
        CriterioBase criterio = new CriterioCreditosAsc();
        afirmarOrden(criterio,
                List.of(combinacion(1, 9), combinacion(2, 3), combinacion(3, 3)),
                List.of(2, 3, 1));
        afirmar("Creditos asc".equals(criterio.getNombre()), "el nombre se conserva");
    }

    // ---- Utilidades de construccion ----

    static Horario bloque(DayOfWeek dia, String inicio, String fin) {
        return new Horario(dia, LocalTime.parse(inicio), LocalTime.parse(fin));
    }

    static Curso curso(String codigo, int creditos, Horario... bloques) {
        return new Curso("Ingenieria en Computadores", codigo, "curso " + codigo, 1,
                creditos, "computacion", List.of(bloques));
    }

    /** Combinacion valida con los cursos dados; los creditos se suman. */
    static Combinacion combinacion(int id, Curso... cursos) {
        int total = 0;
        for (Curso c : cursos) {
            total += c.getCreditos();
        }
        return new Combinacion(id, total, List.of(cursos), true, null, null, null, null, null);
    }

    /** Combinacion sin horarios con un total de creditos dado. */
    static Combinacion combinacion(int id, int creditos) {
        return combinacion(id, curso("C" + id, creditos));
    }

    // ---- Aserciones ----

    private static void ejecutar(String nombre, Runnable prueba) {
        try {
            prueba.run();
            aprobadas++;
        } catch (AssertionError | RuntimeException e) {
            fallidas.add(nombre + ": " + e.getMessage());
        }
    }

    static void afirmar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    static void afirmarIgual(Object esperado, Object obtenido, String mensaje) {
        if (!esperado.equals(obtenido)) {
            throw new AssertionError(mensaje + " (esperado " + esperado + ", obtenido " + obtenido + ")");
        }
    }

    /** Ordena una copia y compara la secuencia de ids resultante. */
    static void afirmarOrden(CriterioBase criterio, List<Combinacion> entrada, List<Integer> idsEsperados) {
        List<Combinacion> copia = new ArrayList<>(entrada);
        copia.sort(criterio);
        List<Integer> ids = new ArrayList<>();
        for (Combinacion c : copia) {
            ids.add(c.getId());
        }
        afirmarIgual(idsEsperados, ids, "orden de " + criterio.getNombre());
    }
}
