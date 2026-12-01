
package datos;

import com.google.gson.*;
import modelo.Combinacion;
import modelo.Curso;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LectorResultadosJson {

    // Lee los resultados generados por Prolog
    public List<Combinacion> leer(Path ruta) throws IOException {
        List<Combinacion> combinaciones = new ArrayList<>();

        try (Reader archivo = Files.newBufferedReader(
                ruta, StandardCharsets.UTF_8)) {

            JsonObject datos = JsonParser.parseReader(archivo)
                    .getAsJsonObject();

            JsonArray resultados =
                    datos.getAsJsonArray("resultados");

            for (JsonElement elemento : resultados) {
                JsonObject resultado = elemento.getAsJsonObject();

                int id = resultado.get("id").getAsInt();
                int creditosTotales =
                        resultado.get("creditos_totales").getAsInt();
                boolean cumple = resultado.get("cumple").getAsBoolean();

                List<Curso> cursos = new ArrayList<>();

                JsonArray selecciones =
                        resultado.getAsJsonArray("selecciones");

                for (JsonElement seleccion : selecciones) {
                    JsonObject dato = seleccion.getAsJsonObject();

                    String carrera = dato.get("carrera").getAsString();
                    String codigo = dato.get("codigo").getAsString();
                    int grupo = dato.get("grupo").getAsInt();
                    int creditos = dato.get("creditos").getAsInt();
                    String area = dato.get("area").getAsString();

                    cursos.add(new Curso(
                            carrera,
                            codigo,
                            codigo,
                            grupo,
                            creditos,
                            area,
                            List.of()
                    ));
                }

                String regla = null;
                String detalle = null;

                JsonElement razon = resultado.get("razon");

                if (razon != null && !razon.isJsonNull()) {
                    JsonObject objetoRazon = razon.getAsJsonObject();
                    regla = objetoRazon.get("regla").getAsString();
                    detalle = objetoRazon.get("detalle").getAsString();
                }

                String codigoQuitar = null;
                String carreraQuitar = null;
                Integer grupoQuitar = null;

                JsonElement quitar = resultado.get("curso_a_quitar");

                if (quitar != null && !quitar.isJsonNull()) {
                    JsonObject cursoQuitar = quitar.getAsJsonObject();

                    codigoQuitar =
                            cursoQuitar.get("codigo").getAsString();
                    carreraQuitar =
                            cursoQuitar.get("carrera").getAsString();
                    grupoQuitar =
                            cursoQuitar.get("grupo").getAsInt();
                }

                combinaciones.add(new Combinacion(
                        id,
                        creditosTotales,
                        cursos,
                        cumple,
                        regla,
                        detalle,
                        codigoQuitar,
                        carreraQuitar,
                        grupoQuitar
                ));
            }
        } catch (JsonParseException | IllegalStateException |
                 NullPointerException error) {
            throw new IOException(
                    "JSON de resultados invalido: " + ruta, error);
        }

        return combinaciones;
    }
}
