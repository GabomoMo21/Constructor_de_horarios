package vista;

import modelo.Combinacion;
import modelo.Contratos;
import modelo.Curso;
import modelo.Horario;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class PanelHorario extends JPanel implements Contratos.Observador {

    private static final String[] DIAS = {
        "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"
    };

    private static final Color[] COLORES = {
        new Color(242, 239, 181),
        new Color(208, 225, 242),
        new Color(214, 230, 206),
        new Color(245, 216, 190),
        new Color(230, 215, 239),
        new Color(245, 210, 210),
        new Color(190, 230, 225),
        new Color(225, 205, 180),
        new Color(200, 205, 245),
        new Color(245, 205, 230)
    };

    private static final int ANCHO_HORAS = 60;
    private static final int ANCHO_MINIMO_DIA = 84;
    private static final int ALTO_ENCABEZADO = 30;
    private static final int ALTO_HORA = 100;
    private static final int ESPACIO_CORTO = 2;
    private static final int ESPACIO_LARGO = 10;

    private int diasVisibles = 5;
    private int horaInicio = 7;
    private int horaFin = 22;

    private final Map<String, Color> coloresCursos = new LinkedHashMap<>();
    private Combinacion combinacion;

    private final Cuadricula cuadricula;
    private final EncabezadoDias encabezadoDias;
    private final ColumnaHoras columnaHoras;
    private final JScrollPane desplazamiento;

    public PanelHorario() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Horario semanal"));

        cuadricula = new Cuadricula();
        encabezadoDias = new EncabezadoDias();
        columnaHoras = new ColumnaHoras();

        desplazamiento = new JScrollPane(cuadricula);
        desplazamiento.setColumnHeaderView(encabezadoDias);
        desplazamiento.setRowHeaderView(columnaHoras);

        JLabel esquina = new JLabel("Hora", SwingConstants.CENTER);
        esquina.setOpaque(true);
        esquina.setBackground(new Color(220, 220, 220));
        esquina.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.GRAY));
        desplazamiento.setCorner(JScrollPane.UPPER_LEFT_CORNER, esquina);

        desplazamiento.getVerticalScrollBar().setUnitIncrement(24);
        desplazamiento.getHorizontalScrollBar().setUnitIncrement(24);

        add(desplazamiento, BorderLayout.CENTER);
    }

    @Override
    public void actualizar(Contratos.EstadoVista estadoVista) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(estadoVista));
            return;
        }

        combinacion = estadoVista.getSeleccionada();
        diasVisibles = 5;
        horaInicio = 7;
        horaFin = 22;

        if (combinacion != null) {
            for (Curso curso : combinacion.getCursos()) {
                obtenerColor(curso);
                for (Horario horario : curso.getHorarios()) {
                    diasVisibles = Math.max(diasVisibles, horario.getDia().getValue());
                    horaInicio = Math.min(horaInicio, horario.getInicio().getHour());
                    int fin = (horario.getFin().toSecondOfDay() + 3599) / 3600;
                    horaFin = Math.max(horaFin, fin);
                }
            }
        }

        cuadricula.bloques.clear();
        cuadricula.revalidate();
        encabezadoDias.revalidate();
        columnaHoras.revalidate();
        desplazamiento.revalidate();
        cuadricula.repaint();
        encabezadoDias.repaint();
        columnaHoras.repaint();
    }

    private int altoCuadricula() {
        return (horaFin - horaInicio) * ALTO_HORA;
    }

    private int posicionY(LocalTime hora) {
        int segundos = hora.toSecondOfDay() - horaInicio * 3600;
        return segundos * ALTO_HORA / 3600;
    }

    private int posicionX(int dia, int ancho) {
        return dia * Math.max(0, ancho - 1) / diasVisibles;
    }

    private Color obtenerColor(Curso curso) {
        String clave = curso.getCarrera() + "|" + curso.getCodigo();

        if (!coloresCursos.containsKey(clave)) {
            int indice = coloresCursos.size();
            Color color;

            if (indice < COLORES.length) {
                color = COLORES[indice];
            } else {
                int intento = indice;
                do {
                    color = Color.getHSBColor(
                        (intento * 0.618034f) % 1.0f, 0.25f, 0.95f
                    );
                    intento++;
                } while (coloresCursos.containsValue(color));
            }

            coloresCursos.put(clave, color);
        }

        return coloresCursos.get(clave);
    }

    private class EncabezadoDias extends JPanel {
        public EncabezadoDias() {
            setBackground(new Color(220, 220, 220));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(cuadricula.getPreferredSize().width, ALTO_ENCABEZADO);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D dibujo = (Graphics2D) g.create();
            dibujo.setFont(getFont().deriveFont(Font.PLAIN));
            FontMetrics fuente = dibujo.getFontMetrics();
            int baseY = (getHeight() - fuente.getHeight()) / 2 + fuente.getAscent();

            for (int i = 0; i < diasVisibles; i++) {
                int x = posicionX(i, getWidth());
                int ancho = posicionX(i + 1, getWidth()) - x;
                dibujo.setColor(Color.BLACK);
                dibujo.drawString(DIAS[i], x + (ancho - fuente.stringWidth(DIAS[i])) / 2, baseY);
                dibujo.setColor(Color.GRAY);
                dibujo.drawLine(x, 0, x, getHeight() - 1);
            }

            dibujo.setColor(Color.GRAY);
            dibujo.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            dibujo.dispose();
        }
    }

    private class ColumnaHoras extends JPanel {
        public ColumnaHoras() {
            setBackground(new Color(240, 240, 240));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(ANCHO_HORAS, altoCuadricula() + 1);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D dibujo = (Graphics2D) g.create();
            dibujo.setFont(getFont().deriveFont(Font.PLAIN));
            FontMetrics fuente = dibujo.getFontMetrics();

            for (int hora = horaInicio; hora <= horaFin; hora++) {
                int y = (hora - horaInicio) * ALTO_HORA;
                dibujo.setColor(Color.GRAY);
                dibujo.drawLine(0, y, getWidth() - 1, y);

                if (hora < horaFin) {
                    String texto = String.format("%02d:00", hora);
                    dibujo.setColor(Color.BLACK);
                    dibujo.drawString(texto, (getWidth() - fuente.stringWidth(texto)) / 2,
                        y + fuente.getAscent() + 3);
                }
            }

            dibujo.setColor(Color.GRAY);
            dibujo.drawLine(getWidth() - 1, 0, getWidth() - 1, altoCuadricula());
            dibujo.dispose();
        }
    }

    private class Cuadricula extends JPanel implements Scrollable {
        private final Map<Rectangle, String> bloques = new LinkedHashMap<>();

        public Cuadricula() {
            setBackground(Color.WHITE);
            setToolTipText("");
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(diasVisibles * ANCHO_MINIMO_DIA + 1, altoCuadricula() + 1);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            int espacio = orientacion == SwingConstants.VERTICAL ? visible.height : visible.width;
            return Math.max(24, espacio - 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport
                && getParent().getWidth() >= getPreferredSize().width;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D dibujo = (Graphics2D) g.create();
            dibujo.setFont(getFont().deriveFont(Font.PLAIN));

            int ancho = getWidth() - 1;
            int alto = altoCuadricula();

            dibujo.setColor(Color.GRAY);
            for (int i = 0; i <= diasVisibles; i++) {
                int x = posicionX(i, getWidth());
                dibujo.drawLine(x, 0, x, alto);
            }

            for (int hora = horaInicio; hora <= horaFin; hora++) {
                int y = (hora - horaInicio) * ALTO_HORA;
                dibujo.setColor(Color.GRAY);
                dibujo.drawLine(0, y, ancho, y);

                if (hora < horaFin) {
                    dibujo.setColor(new Color(220, 220, 220));
                    dibujo.drawLine(0, y + ALTO_HORA / 2, ancho, y + ALTO_HORA / 2);
                }
            }

            bloques.clear();
            if (combinacion != null) {
                for (Curso curso : combinacion.getCursos()) {
                    for (Horario horario : curso.getHorarios()) {
                        dibujarBloque(dibujo, curso, horario);
                    }
                }
            }

            dibujo.dispose();
        }

        private void dibujarBloque(Graphics2D dibujo, Curso curso, Horario horario) {
            int dia = horario.getDia().getValue() - 1;
            int izquierda = posicionX(dia, getWidth());
            int derecha = posicionX(dia + 1, getWidth());

            int x = izquierda + 2;
            int y = posicionY(horario.getInicio());
            int ancho = Math.max(1, derecha - izquierda - 4);
            int alto = Math.max(1, posicionY(horario.getFin()) - y);

            dibujo.setColor(obtenerColor(curso));
            dibujo.fillRect(x, y, ancho, alto);
            dibujo.setColor(Color.GRAY);
            dibujo.drawRect(x, y, ancho - 1, alto - 1);

            Graphics2D texto = (Graphics2D) dibujo.create();
            texto.clipRect(x + 3, y + 4, Math.max(0, ancho - 6), Math.max(0, alto - 8));
            texto.setColor(Color.BLACK);
            texto.setFont(getFont().deriveFont(Font.PLAIN));

            List<String> lineas = construirLineas(curso, horario, texto, ancho - 8);
            FontMetrics fuente = texto.getFontMetrics();
            String horas = horario.getInicio() + " - " + horario.getFin();

            while (texto.getFont().getSize2D() > 9f
                    && (fuente.stringWidth(horas) > ancho - 8
                        || fuente.stringWidth(curso.getCodigo()) > ancho - 8
                        || fuente.stringWidth("Grupo " + curso.getGrupo()) > ancho - 8
                        || lineas.size() * fuente.getHeight() > alto - 8)) {
                texto.setFont(texto.getFont().deriveFont(texto.getFont().getSize2D() - 1f));
                lineas = construirLineas(curso, horario, texto, ancho - 8);
                fuente = texto.getFontMetrics();
            }

            int altoLinea = fuente.getHeight();
            int[] espacios = new int[lineas.size() - 1];
            int totalEspacios = 0;

            for (int i = 0; i < espacios.length; i++) {
                espacios[i] = (i == 1 || i == lineas.size() - 2)
                    ? ESPACIO_LARGO : ESPACIO_CORTO;
                totalEspacios += espacios[i];
            }

            int espacioDisponible = Math.max(0, alto - 8 - lineas.size() * altoLinea);
            if (totalEspacios > espacioDisponible) {
                double factor = (double) espacioDisponible / totalEspacios;
                totalEspacios = 0;
                for (int i = 0; i < espacios.length; i++) {
                    espacios[i] = (int) (espacios[i] * factor);
                    totalEspacios += espacios[i];
                }
            }

            int altoTexto = lineas.size() * altoLinea + totalEspacios;
            int textoY = y + Math.max(4, (alto - altoTexto) / 2) + fuente.getAscent();

            for (int i = 0; i < lineas.size(); i++) {
                String linea = lineas.get(i);
                int textoX = x + (ancho - fuente.stringWidth(linea)) / 2;
                texto.drawString(linea, textoX, textoY);
                textoY += altoLinea;
                if (i < espacios.length) {
                    textoY += espacios[i];
                }
            }

            texto.dispose();
            bloques.put(new Rectangle(x, y, ancho, alto),
                curso.getCodigo() + " - " + TextosVista.nombreCurso(curso.getNombre())
                + " | Grupo " + curso.getGrupo()
                + " | " + horas);
        }

        private List<String> construirLineas(Curso curso, Horario horario,
                Graphics2D dibujo, int anchoDisponible) {
            List<String> lineas = new ArrayList<>();
            lineas.add(curso.getCodigo());
            lineas.add("Grupo " + curso.getGrupo());
            lineas.addAll(dividirTexto(TextosVista.nombreCurso(curso.getNombre()), dibujo, anchoDisponible));
            lineas.add(horario.getInicio() + " - " + horario.getFin());
            return lineas;
        }

        private List<String> dividirTexto(String texto, Graphics2D dibujo, int anchoDisponible) {
            List<String> lineas = new ArrayList<>();
            FontMetrics fuente = dibujo.getFontMetrics();
            int limite = Math.max(1, anchoDisponible);
            String linea = "";

            for (String palabra : texto.split("\\s+")) {
                String prueba = linea.isEmpty() ? palabra : linea + " " + palabra;
                if (!linea.isEmpty() && fuente.stringWidth(prueba) > limite) {
                    lineas.add(linea);
                    linea = "";
                }
                if (linea.isEmpty()) {
                    while (palabra.length() > 1 && fuente.stringWidth(palabra) > limite) {
                        int corte = palabra.length() - 1;
                        while (corte > 1 && fuente.stringWidth(palabra.substring(0, corte)) > limite) {
                            corte--;
                        }
                        lineas.add(palabra.substring(0, corte));
                        palabra = palabra.substring(corte);
                    }
                    linea = palabra;
                } else {
                    linea = prueba;
                }
            }

            if (!linea.isEmpty()) {
                lineas.add(linea);
            }
            return lineas;
        }

        @Override
        public String getToolTipText(MouseEvent evento) {
            for (Map.Entry<Rectangle, String> bloque : bloques.entrySet()) {
                if (bloque.getKey().contains(evento.getPoint())) {
                    return bloque.getValue();
                }
            }
            return null;
        }
    }
}
