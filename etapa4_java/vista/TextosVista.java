package vista;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TextosVista {

    private static final Set<String> CONECTORES = Set.of(
        "a", "al", "ante", "bajo", "con", "contra", "de", "del",
        "desde", "durante", "el", "en", "entre", "hacia", "hasta",
        "la", "las", "lo", "los", "mediante", "para", "por", "según",
        "sin", "sobre", "tras", "un", "una", "unos", "unas",
        "y", "e", "o", "u", "ni", "que"
    );

    private static final Pattern PALABRA = Pattern.compile("[\\p{L}\\p{M}]+");

    private TextosVista() {
    }

    static String nombreRegla(String regla) {
        if (regla == null) {
            return null;
        }

        return switch (regla) {
            case "balance" -> "Balance";
            case "incompatibilidad" -> "Incompatibilidad";
            case "limite_area" -> "Límite por área";
            default -> regla;
        };
    }

    static String nombreCurso(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return nombre;
        }

        Matcher palabras = PALABRA.matcher(nombre.strip());
        StringBuilder resultado = new StringBuilder();
        boolean primera = true;

        while (palabras.find()) {
            String palabra = palabras.group();
            String minuscula = palabra.toLowerCase(Locale.ROOT);
            String formateada;

            if (!primera && CONECTORES.contains(minuscula)) {
                formateada = minuscula;
            } else if (minuscula.matches("i|ii|iii|iv|v|vi|vii|viii|ix|x")) {
                formateada = minuscula.toUpperCase(Locale.ROOT);
            } else {
                int inicial = palabra.codePointAt(0);
                formateada = new String(Character.toChars(
                        Character.toUpperCase(inicial)))
                        + palabra.substring(Character.charCount(inicial));
            }

            palabras.appendReplacement(resultado, Matcher.quoteReplacement(formateada));
            primera = false;
        }

        palabras.appendTail(resultado);
        return resultado.toString();
    }
}
