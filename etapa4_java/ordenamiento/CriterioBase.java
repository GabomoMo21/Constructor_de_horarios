package ordenamiento;

import java.util.Objects;

import modelo.Combinacion;
import modelo.Contratos.CriterioOrden;


public abstract class CriterioBase implements CriterioOrden {
    private final String nombre;

    protected CriterioBase(String nombre) {
        this.nombre = Objects.requireNonNull(nombre);
    }

    @Override
    public final String getNombre() {
        return nombre;
    }


    @Override
    public final int compare(Combinacion a, Combinacion b) {
        int resultado = compararMetrica(a, b);
        if (resultado != 0) {
            return resultado;
        }
        return Integer.compare(a.getId(), b.getId());
    }

    protected abstract int compararMetrica(Combinacion a, Combinacion b);

    @Override
    public String toString() {
        return nombre;
    }
}
