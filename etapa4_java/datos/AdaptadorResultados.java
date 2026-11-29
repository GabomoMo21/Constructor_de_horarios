package datos;

import modelo.Combinacion;
import modelo.Curso;
import modelo.Contratos.FuenteDatos;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdaptadorResultados implements FuenteDatos {

    private final LectorResultadosJson lectorJson;
    private final LectorCatalogoCsv lectorCsv;

    public AdaptadorResultados() {
        lectorJson = new LectorResultadosJson();
        lectorCsv = new LectorCatalogoCsv();
    }

    // Une los resultados de Prolog con el catalogo de C
    @Override
    public List<Combinacion> cargar(
            Path resultadosJson,
            Path catalogoCsv) throws IOException {

        List<Combinacion> resultados =
                lectorJson.leer(resultadosJson);

        Map<String, LectorCatalogoCsv.DatosGrupo> catalogo =
                lectorCsv.leer(catalogoCsv);

        List<Combinacion> combinaciones = new ArrayList<>();

        for (Combinacion combinacion : resultados) {
            List<Curso> cursos = new ArrayList<>();

            for (Curso curso : combinacion.getCursos()) {
                LectorCatalogoCsv.DatosGrupo datos =
                        catalogo.get(curso.clave());

                if (datos == null) {
                    throw new IOException(
                            "Grupo no encontrado: " + curso.clave());
                }

                Curso completo = new Curso(
                        curso.getCarrera(),
                        curso.getCodigo(),
                        datos.getNombre(),
                        curso.getGrupo(),
                        curso.getCreditos(),
                        curso.getArea(),
                        datos.getHorarios()
                );

                cursos.add(completo);
            }

            Combinacion completa = new Combinacion(
                    combinacion.getId(),
                    combinacion.getCreditosTotales(),
                    cursos,
                    combinacion.isCumple(),
                    combinacion.getReglaRechazo(),
                    combinacion.getDetalleRechazo(),
                    combinacion.getCursoAQuitarCodigo(),
                    combinacion.getCursoAQuitarCarrera(),
                    combinacion.getCursoAQuitarGrupo()
            );

            combinaciones.add(completa);
        }

        return combinaciones;
    }
}
