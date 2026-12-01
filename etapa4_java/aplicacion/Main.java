package aplicacion;

import datos.AdaptadorResultados;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import modelo.Combinacion;
import modelo.Contratos.CriterioOrden;
import modelo.Contratos.FuenteDatos;
import ordenamiento.CriteriosDisponibles;
import vista.VentanaPrincipal;

public class Main {
    public static ControladorAplicacion cargar(FuenteDatos fuente, CriterioOrden criterio,
                                               Path resultados, Path catalogo) throws IOException {
        List<Combinacion> combinaciones = fuente.cargar(resultados, catalogo);
        return new ControladorAplicacion(combinaciones, criterio);
    }

    public static void main(String[] args) {
        if (args.length != 0 && args.length != 2) {
            System.err.println("Uso: java -jar CEmestre.jar [resultados.json catalogo_procesado.csv]");
            System.exit(1);
        }

        Path resultados = Path.of(args.length == 2 ? args[0] : "datos/salida/resultados.json");
        Path catalogo = Path.of(args.length == 2 ? args[1] : "datos/salida/catalogo_procesado.csv");

        try {
            List<CriterioOrden> criterios = CriteriosDisponibles.todos();
            ControladorAplicacion controlador = cargar(
                    new AdaptadorResultados(), criterios.get(0), resultados, catalogo);

            System.out.println("Combinaciones cargadas: " + controlador.getEstado().getOrdenadas().size());
            SwingUtilities.invokeLater(() -> {
                VentanaPrincipal ventana = new VentanaPrincipal(controlador, criterios);
                ventana.setVisible(true);
            });
        } catch (IOException | IllegalArgumentException error) {
            String mensaje = "No se pudieron cargar los datos: " + error.getMessage();
            System.err.println(mensaje);
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null, mensaje, "CEmestre", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            });
        }
    }
}
