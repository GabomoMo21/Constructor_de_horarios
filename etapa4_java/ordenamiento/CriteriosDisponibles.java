package ordenamiento;

import java.util.List;

import modelo.Contratos.CriterioOrden;

/**
 * Criterios que ofrece el selector de la interfaz. Quien los usa solo conoce
 * {@link CriterioOrden}, por lo que puede intercambiarlos sin saber su clase.
 */
public final class CriteriosDisponibles {

    private CriteriosDisponibles() { }

    /** Lista inmutable de criterios; el primero es el criterio por defecto. */
    public static List<CriterioOrden> todos() {
        return List.of(
                new CriterioMenosDias(),
                new CriterioMenosHuecos(),
                new CriterioInicioPromedio(),
                new CriterioMasCreditos());
    }
}
