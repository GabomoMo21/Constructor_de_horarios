package vista;

final class TextosVista {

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
}
