package aplicacion;

import java.util.ArrayList;
import java.util.List;
import modelo.Combinacion;
import modelo.Contratos.CriterioOrden;
import modelo.Contratos.EstadoAplicacion;
import modelo.Contratos.EstadoVista;
import modelo.Contratos.Observador;

public class ControladorAplicacion implements EstadoAplicacion {
    private final List<Combinacion> combinaciones;
    private final List<Observador> observadores;
    private List<Combinacion> ordenadas;
    private Combinacion seleccionada;
    private CriterioOrden criterio;

    public ControladorAplicacion(List<Combinacion> combinaciones, CriterioOrden criterio) {
        if (combinaciones == null || criterio == null) {
            throw new IllegalArgumentException("Faltan datos para iniciar");
        }

        this.combinaciones = new ArrayList<>(combinaciones);
        this.observadores = new ArrayList<>();
        this.criterio = criterio;
        ordenar();

        if (!ordenadas.isEmpty()) {
            seleccionada = ordenadas.get(0);
        }
    }

    @Override
    public EstadoVista getEstado() {
        return new EstadoVista(ordenadas, seleccionada, criterio.getNombre());
    }

    @Override
    public void agregarObservador(Observador observador) {
        if (observador == null) {
            throw new IllegalArgumentException("El observador no puede ser null");
        }
        if (!observadores.contains(observador)) {
            observadores.add(observador);
            observador.actualizar(getEstado());
        }
    }

    @Override
    public void quitarObservador(Observador observador) {
        observadores.remove(observador);
    }

    @Override
    public void cambiarCriterio(CriterioOrden nuevoCriterio) {
        if (nuevoCriterio == null) {
            throw new IllegalArgumentException("El criterio no puede ser null");
        }
        criterio = nuevoCriterio;
        ordenar();
        notificarObservadores();
    }

    @Override
    public void seleccionarCombinacion(int id) {
        for (Combinacion combinacion : combinaciones) {
            if (combinacion.getId() == id) {
                seleccionada = combinacion;
                notificarObservadores();
                return;
            }
        }
        throw new IllegalArgumentException("No existe la combinacion " + id);
    }

    private void ordenar() {
        ordenadas = new ArrayList<>(combinaciones);
        ordenadas.sort(criterio);
    }

    private void notificarObservadores() {
        EstadoVista estado = getEstado();
        for (Observador observador : new ArrayList<>(observadores)) {
            observador.actualizar(estado);
        }
    }
}
