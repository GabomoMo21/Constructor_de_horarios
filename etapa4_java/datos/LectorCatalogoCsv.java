
package datos;

import modelo.Horario;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LectorCatalogoCsv {

    // Informacion que se obtiene de cada grupo
    public static class DatosGrupo {
        private final String nombre;
        private final List<Horario> horarios;

        public DatosGrupo(String nombre, List<Horario> horarios) {
            this.nombre = nombre;
            this.horarios = List.copyOf(horarios);
        }

        public String getNombre() {
            return nombre;
        }

        public List<Horario> getHorarios() {
            return horarios;
        }
    }

    // Lee el catalogo y organiza los grupos por su identificador
    public Map<String, DatosGrupo> leer(Path ruta) throws IOException {
        Map<String, DatosGrupo> catalogo = new HashMap<>();

        List<String> lineas =
                Files.readAllLines(ruta, StandardCharsets.UTF_8);

        if (lineas.isEmpty()) {
            throw new IOException("El catalogo esta vacio");
        }

        String encabezado = lineas.get(0).replace("\uFEFF", "");
        List<String> columnas = separarCsv(encabezado);

        int indiceCarrera = columnas.indexOf("Carrera");
        int indiceCodigo = columnas.indexOf("Codigo");
        int indiceNombre = columnas.indexOf("Nombre");
        int indiceHorarios = columnas.indexOf("Horarios");

        if (indiceCarrera < 0 || indiceCodigo < 0 ||
            indiceNombre < 0 || indiceHorarios < 0) {
            throw new IOException("Faltan columnas del catalogo");
        }

        for (int i = 1; i < lineas.size(); i++) {
            if (lineas.get(i).isBlank()) {
                continue;
            }

            List<String> campos = separarCsv(lineas.get(i));

            if (campos.size() != columnas.size()) {
                throw new IOException(
                        "Fila CSV invalida: " + (i + 1));
            }

            String carrera = campos.get(indiceCarrera);
            String codigo = campos.get(indiceCodigo);
            String nombre = campos.get(indiceNombre);
            String textoHorarios = campos.get(indiceHorarios);

            if (textoHorarios.isBlank() ||
                textoHorarios.equalsIgnoreCase("No hay")) {
                continue;
            }

            String[] grupos = textoHorarios.split("\\s*\\|\\s*");

            for (String textoGrupo : grupos) {
                String[] partes = textoGrupo.split("=", 2);

                if (partes.length != 2 ||
                    !partes[0].trim().matches("G\\d+")) {
                    throw new IOException(
                            "Grupo invalido en " + codigo);
                }

                int numero = Integer.parseInt(
                        partes[0].trim().substring(1));

                List<Horario> horarios = new ArrayList<>();
                String[] bloques = partes[1].split(";");

                for (String bloque : bloques) {
                    String texto = bloque.trim();

                    if (!texto.matches(
                            "[A-Z]{3}\\[\\d{2}:\\d{2}-\\d{2}:\\d{2}\\]")) {
                        throw new IOException(
                                "Horario invalido: " + texto);
                    }

                    String diaTexto = texto.substring(0, 3);
                    int inicioCorchete = texto.indexOf('[');
                    int guion = texto.indexOf('-');
                    int finCorchete = texto.indexOf(']');

                    String inicioTexto = texto.substring(
                            inicioCorchete + 1, guion);
                    String finTexto = texto.substring(
                            guion + 1, finCorchete);

                    horarios.add(new Horario(
                            convertirDia(diaTexto),
                            LocalTime.parse(inicioTexto),
                            LocalTime.parse(finTexto)
                    ));
                }

                String clave = carrera + "|" + codigo + "|" + numero;

                if (catalogo.containsKey(clave)) {
                    throw new IOException(
                            "Grupo duplicado en el catalogo: " + clave);
                }

                catalogo.put(
                        clave,
                        new DatosGrupo(nombre, horarios)
                );
            }
        }

        return catalogo;
    }

    // Separa campos CSV respetando textos entre comillas
    private List<String> separarCsv(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char caracter = linea.charAt(i);

            if (caracter == '"') {
                if (entreComillas && i + 1 < linea.length()
                        && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (caracter == ',' && !entreComillas) {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(caracter);
            }
        }

        campos.add(actual.toString());
        return campos;
    }

    // Convierte los dias del CSV a DayOfWeek
    private DayOfWeek convertirDia(String dia) {
        return switch (dia) {
            case "LUN" -> DayOfWeek.MONDAY;
            case "MAR" -> DayOfWeek.TUESDAY;
            case "MIE" -> DayOfWeek.WEDNESDAY;
            case "JUE" -> DayOfWeek.THURSDAY;
            case "VIE" -> DayOfWeek.FRIDAY;
            case "SAB" -> DayOfWeek.SATURDAY;
            case "DOM" -> DayOfWeek.SUNDAY;
            default -> throw new IllegalArgumentException(
                    "Dia no reconocido: " + dia);
        };
    }
}
