package pruebas;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import modelo.Combinacion;
import modelo.Contratos.CriterioOrden;
import modelo.Curso;
import modelo.Horario;
import ordenamiento.CriterioBase;
import ordenamiento.CriterioInicioPromedio;
import ordenamiento.CriterioMasCreditos;
import ordenamiento.CriterioMenosDias;
import ordenamiento.CriterioMenosHuecos;
import ordenamiento.CriteriosDisponibles;
import ordenamiento.MetricasHorario;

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
        ejecutar("dias en el TEC cuenta dias distintos", PruebasOrdenamiento::diasCuentaDiasDistintos);
        ejecutar("menos dias ordena ascendente", PruebasOrdenamiento::menosDiasOrdena);
        ejecutar("menos dias desempata por id", PruebasOrdenamiento::menosDiasEmpate);
        ejecutar("bloques contiguos no generan hueco", PruebasOrdenamiento::huecosContiguos);
        ejecutar("huecos se suman por dia aunque esten desordenados", PruebasOrdenamiento::huecosVariosDias);
        ejecutar("menos huecos ordena ascendente", PruebasOrdenamiento::menosHuecosOrdena);
        ejecutar("menos huecos desempata por id", PruebasOrdenamiento::menosHuecosEmpate);
        ejecutar("inicio promedio usa la primera clase de cada dia", PruebasOrdenamiento::inicioPrimeraClase);
        ejecutar("inicio promedio ordena y deja sin horarios al final", PruebasOrdenamiento::inicioPromedioOrdena);
        ejecutar("inicio promedio desempata por id", PruebasOrdenamiento::inicioPromedioEmpate);
        ejecutar("mas creditos ordena descendente con creditos cero", PruebasOrdenamiento::masCreditosOrdena);
        ejecutar("mas creditos desempata por id", PruebasOrdenamiento::masCreditosEmpate);
        ejecutar("hay cuatro criterios con nombres unicos", PruebasOrdenamiento::criteriosDisponibles);
        ejecutar("ordenar no altera la lista ni las combinaciones", PruebasOrdenamiento::ordenarNoModifica);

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

    // ---- Menos dias en el TEC ----

    private static void diasCuentaDiasDistintos() {
        Combinacion c = combinacion(1,
                curso("CE1101", 3, bloque(MONDAY, "07:30", "09:20"), bloque(MONDAY, "13:00", "14:50")),
                curso("MA0101", 2, bloque(MONDAY, "10:00", "11:50"), bloque(WEDNESDAY, "07:30", "09:20")));
        afirmarIgual(2, new MetricasHorario(c).getDiasEnTec(), "lunes repetido cuenta una vez");
        afirmarIgual(0, new MetricasHorario(combinacion(2, 3)).getDiasEnTec(), "sin bloques no hay dias");
    }

    private static void menosDiasOrdena() {
        Combinacion tresDias = combinacion(1, curso("A", 3,
                bloque(MONDAY, "07:30", "09:20"), bloque(WEDNESDAY, "07:30", "09:20"), bloque(FRIDAY, "07:30", "09:20")));
        Combinacion unDia = combinacion(2, curso("B", 3, bloque(TUESDAY, "07:30", "09:20")));
        Combinacion dosDias = combinacion(3, curso("C", 3,
                bloque(TUESDAY, "07:30", "09:20"), bloque(THURSDAY, "07:30", "09:20")));
        afirmarOrden(new CriterioMenosDias(), List.of(tresDias, unDia, dosDias), List.of(2, 3, 1));
    }

    private static void menosDiasEmpate() {
        Combinacion martesJueves = combinacion(7, curso("A", 3,
                bloque(TUESDAY, "07:30", "09:20"), bloque(THURSDAY, "07:30", "09:20")));
        Combinacion lunesMiercoles = combinacion(4, curso("B", 4,
                bloque(MONDAY, "13:00", "14:50"), bloque(WEDNESDAY, "13:00", "14:50")));
        CriterioMenosDias criterio = new CriterioMenosDias();
        afirmar(criterio.compare(lunesMiercoles, martesJueves) < 0, "con 2 dias cada una gana el id menor");
        afirmarOrden(criterio, List.of(martesJueves, lunesMiercoles), List.of(4, 7));
    }

    // ---- Menos huecos ----

    private static void huecosContiguos() {
        Combinacion c = combinacion(1,
                curso("A", 3, bloque(MONDAY, "07:30", "09:20")),
                curso("B", 3, bloque(MONDAY, "09:20", "11:00")));
        afirmarIgual(0L, new MetricasHorario(c).getMinutosHuecos(), "07:30-09:20 y 09:20-11:00");
        afirmarIgual(0L, new MetricasHorario(combinacion(2, 3)).getMinutosHuecos(), "sin bloques");
    }

    private static void huecosVariosDias() {
        // Lunes: 07:30-09:20, (40 min), 10:00-11:50, (70 min), 13:00-14:50 -> 110
        // Martes: 08:00-09:00, (60 min), 10:00-11:00 -> 60; un solo bloque el miercoles -> 0
        Combinacion c = combinacion(1,
                curso("A", 3, bloque(MONDAY, "13:00", "14:50"), bloque(TUESDAY, "10:00", "11:00")),
                curso("B", 3, bloque(MONDAY, "07:30", "09:20"), bloque(WEDNESDAY, "07:00", "08:00")),
                curso("C", 3, bloque(MONDAY, "10:00", "11:50"), bloque(TUESDAY, "08:00", "09:00")));
        afirmarIgual(170L, new MetricasHorario(c).getMinutosHuecos(), "110 del lunes + 60 del martes");
    }

    private static void menosHuecosOrdena() {
        Combinacion hueco120 = combinacion(1, curso("A", 3,
                bloque(MONDAY, "07:00", "08:00"), bloque(MONDAY, "10:00", "11:00")));
        Combinacion sinHueco = combinacion(2, curso("B", 3,
                bloque(MONDAY, "07:00", "08:00"), bloque(TUESDAY, "10:00", "11:00")));
        Combinacion hueco30 = combinacion(3, curso("C", 3,
                bloque(FRIDAY, "07:00", "08:00"), bloque(FRIDAY, "08:30", "09:00")));
        afirmarOrden(new CriterioMenosHuecos(), List.of(hueco120, sinHueco, hueco30), List.of(2, 3, 1));
    }

    private static void menosHuecosEmpate() {
        Combinacion a = combinacion(9, curso("A", 3,
                bloque(MONDAY, "07:00", "08:00"), bloque(MONDAY, "09:00", "10:00")));
        Combinacion b = combinacion(5, curso("B", 3,
                bloque(THURSDAY, "13:00", "14:00"), bloque(THURSDAY, "15:00", "16:00")));
        afirmarOrden(new CriterioMenosHuecos(), List.of(a, b), List.of(5, 9));
    }

    // ---- Menor hora promedio de inicio ----

    private static void inicioPrimeraClase() {
        // Lunes empieza 07:30 (450) aunque haya otra a las 13:00; miercoles 09:30 (570) -> 510
        Combinacion c = combinacion(1,
                curso("A", 3, bloque(MONDAY, "13:00", "14:50"), bloque(WEDNESDAY, "09:30", "11:20")),
                curso("B", 3, bloque(MONDAY, "07:30", "09:20")));
        afirmarIgual(510.0, new MetricasHorario(c).getInicioPromedio().getAsDouble(), "promedio de 07:30 y 09:30");
        afirmar(new MetricasHorario(combinacion(2, 3)).getInicioPromedio().isEmpty(), "sin bloques no hay promedio");
    }

    private static void inicioPromedioOrdena() {
        Combinacion tarde = combinacion(1, curso("A", 3, bloque(MONDAY, "17:00", "18:50")));
        Combinacion sinHorario = combinacion(2, 3);
        Combinacion temprano = combinacion(3, curso("B", 3, bloque(TUESDAY, "07:30", "09:20")));
        Combinacion medio = combinacion(4, curso("C", 3,
                bloque(MONDAY, "07:30", "09:20"), bloque(FRIDAY, "13:00", "14:50")));
        afirmarOrden(new CriterioInicioPromedio(), List.of(sinHorario, tarde, medio, temprano), List.of(3, 4, 1, 2));
    }

    private static void inicioPromedioEmpate() {
        // 08:00 y 10:00 promedian 09:00, igual que un solo dia a las 09:00
        Combinacion dosDias = combinacion(8, curso("A", 3,
                bloque(MONDAY, "08:00", "09:00"), bloque(TUESDAY, "10:00", "11:00")));
        Combinacion unDia = combinacion(6, curso("B", 3, bloque(THURSDAY, "09:00", "10:00")));
        afirmarOrden(new CriterioInicioPromedio(), List.of(dosDias, unDia), List.of(6, 8));
        afirmarOrden(new CriterioInicioPromedio(),
                List.of(combinacion(5, 2), combinacion(3, 4)), List.of(3, 5));
    }

    // ---- Mayor cantidad de creditos ----

    private static void masCreditosOrdena() {
        afirmarOrden(new CriterioMasCreditos(),
                List.of(combinacion(1, 0), combinacion(2, 12), combinacion(3, 7)),
                List.of(2, 3, 1));
    }

    private static void masCreditosEmpate() {
        // Mismo total con cursos distintos: solo cuenta el total, luego el id
        Combinacion dosCursos = combinacion(4, curso("A", 4), curso("B", 4));
        Combinacion unCurso = combinacion(2, curso("C", 8));
        afirmarOrden(new CriterioMasCreditos(), List.of(dosCursos, combinacion(9, 10), unCurso),
                List.of(9, 2, 4));
    }

    // ---- Criterios disponibles ----

    private static void criteriosDisponibles() {
        List<CriterioOrden> criterios = CriteriosDisponibles.todos();
        afirmarIgual(4, criterios.size(), "cantidad de criterios");
        Set<String> nombres = new HashSet<>();
        for (CriterioOrden criterio : criterios) {
            nombres.add(criterio.getNombre());
        }
        afirmarIgual(4, nombres.size(), "nombres unicos");
        try {
            criterios.add(new CriterioMasCreditos());
            throw new AssertionError("la lista de criterios debe ser inmutable");
        } catch (UnsupportedOperationException esperado) {
            // correcto
        }
    }

    private static void ordenarNoModifica() {
        Combinacion rechazada = new Combinacion(1, 3,
                List.of(curso("A", 3, bloque(FRIDAY, "07:30", "09:20"))), false,
                "balance", "detalle", "A", "Ingenieria en Computadores", 1);
        Combinacion valida = combinacion(2, curso("B", 4, bloque(MONDAY, "07:30", "09:20")));
        List<Combinacion> original = List.of(rechazada, valida);
        for (CriterioOrden criterio : CriteriosDisponibles.todos()) {
            List<Combinacion> copia = new ArrayList<>(original);
            copia.sort(criterio);
            afirmarIgual(2, copia.size(), "mismo tamano con " + criterio.getNombre());
        }
        afirmar(original.get(0) == rechazada && original.get(1) == valida, "la lista original no cambia");
        afirmar(!rechazada.isCumple(), "el veredicto de Prolog se conserva");
        afirmarIgual("balance", rechazada.getReglaRechazo(), "la razon se conserva");
        afirmarIgual(3, rechazada.getCreditosTotales(), "los creditos se conservan");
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
