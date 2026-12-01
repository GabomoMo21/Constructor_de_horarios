package vista;

import modelo.Combinacion;
import modelo.Contratos;
import modelo.Curso;
import modelo.Horario;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.util.Map;
import java.util.LinkedHashMap;

public class PanelHorario extends JPanel
        implements Contratos.Observador {

    private static final String[] DIAS = {
        "Lunes",
        "Martes",
        "Miércoles",
        "Jueves",
        "Viernes",
        "Sábado",
        "Domingo"
    };

    private static final Color[] COLORES = {
        new Color(242, 239, 181),
        new Color(208, 225, 242),
        new Color(214, 230, 206),
        new Color(245, 216, 190),
        new Color(230, 215, 239),
        new Color(245, 210, 210)
    };

    private static final int ANCHO_HORAS = 60;
    private static final int ANCHO_DIA = 150;
    private static final int ALTO_ENCABEZADO = 30;
    private static final int ALTO_HORA = 100;

    private int horaInicio = 7;
    private int horaFin = 22;

    private Combinacion combinacion;
    private final Cuadricula cuadricula;

    public PanelHorario() {

        setLayout(new BorderLayout());

        setBorder(BorderFactory.createTitledBorder(
            "Horario semanal"
        ));

        cuadricula = new Cuadricula();
        cuadricula.actualizarTamano();

        JScrollPane desplazamiento =
            new JScrollPane(cuadricula);

        desplazamiento.getVerticalScrollBar()
            .setUnitIncrement(24);

        desplazamiento.getHorizontalScrollBar()
            .setUnitIncrement(24);

        add(desplazamiento, BorderLayout.CENTER);
    }

    @Override
    public void actualizar(Contratos.EstadoVista estadoVista) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(estadoVista));
            return;
        }

        combinacion = estadoVista.getSeleccionada();

        horaInicio = 7;
        horaFin = 22;

        if (combinacion != null) {

            for (Curso curso : combinacion.getCursos()) {

                for (Horario horario : curso.getHorarios()) {

                    horaInicio = Math.min(
                        horaInicio,
                        horario.getInicio().getHour()
                    );

                    int fin = (horario.getFin().toSecondOfDay()
                        + 3599) / 3600;

                    horaFin = Math.max(horaFin, fin);
                }
            }
        }

        cuadricula.actualizarTamano();
        cuadricula.repaint();
    }

    private int posicionY(LocalTime hora) {

        int segundos = hora.toSecondOfDay()
            - horaInicio * 3600;

        return ALTO_ENCABEZADO
            + segundos * ALTO_HORA / 3600;
    }

    private Color obtenerColor(Curso curso) {

        String clave = curso.getCarrera()
            + "|" + curso.getCodigo();

        int indice = Math.floorMod(
            clave.hashCode(),
            COLORES.length
        );

        return COLORES[indice];
    }

    private class Cuadricula extends JPanel {

        private final Map<Rectangle, String> bloques =
            new LinkedHashMap<>();

        public Cuadricula() {

            setBackground(Color.WHITE);
            setToolTipText("");
        }

        public void actualizarTamano() {

            int ancho = ANCHO_HORAS
                + DIAS.length * ANCHO_DIA + 1;

            int alto = ALTO_ENCABEZADO
                + (horaFin - horaInicio) * ALTO_HORA + 20;

            setPreferredSize(new Dimension(ancho, alto));
            revalidate();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D dibujo = (Graphics2D) g.create();

            int anchoDia = Math.max(
                ANCHO_DIA,
                (getWidth() - ANCHO_HORAS - 1) / DIAS.length
            );

            int anchoTotal = ANCHO_HORAS
                + DIAS.length * anchoDia;

            int altoTotal = ALTO_ENCABEZADO
                + (horaFin - horaInicio) * ALTO_HORA;

            dibujo.setFont(
                getFont().deriveFont(Font.PLAIN)
            );

            dibujo.setColor(new Color(220, 220, 220));

            dibujo.fillRect(
                0, 0, anchoTotal, ALTO_ENCABEZADO
            );

            dibujo.setColor(new Color(240, 240, 240));

            dibujo.fillRect(
                0, ALTO_ENCABEZADO,
                ANCHO_HORAS,
                altoTotal - ALTO_ENCABEZADO + 19
            );

            dibujo.setColor(Color.BLACK);
            dibujo.drawString("Hora", 15, 20);

            FontMetrics fuente = dibujo.getFontMetrics();

            for (int i = 0; i < DIAS.length; i++) {

                int x = ANCHO_HORAS + i * anchoDia;

                int textoX = x
                    + (anchoDia - fuente.stringWidth(DIAS[i])) / 2;

                dibujo.drawString(DIAS[i], textoX, 20);
            }

            for (int i = 0; i <= DIAS.length; i++) {

                int x = ANCHO_HORAS + i * anchoDia;

                dibujo.setColor(Color.GRAY);
                dibujo.drawLine(x, 0, x, altoTotal);
            }

            for (int hora = horaInicio;
                    hora <= horaFin; hora++) {

                int y = ALTO_ENCABEZADO
                    + (hora - horaInicio) * ALTO_HORA;

                dibujo.setColor(Color.GRAY);
                dibujo.drawLine(0, y, anchoTotal, y);

                dibujo.setColor(Color.BLACK);

                dibujo.drawString(
                    String.format("%02d:00", hora),
                    10,
                    y + 15
                );

                if (hora < horaFin) {

                    dibujo.setColor(new Color(220, 220, 220));

                    dibujo.drawLine(
                        ANCHO_HORAS,
                        y + ALTO_HORA / 2,
                        anchoTotal,
                        y + ALTO_HORA / 2
                    );
                }
            }

            dibujo.setColor(Color.GRAY);
            dibujo.drawRect(0, 0, anchoTotal, altoTotal);

            bloques.clear();

            if (combinacion != null) {

                for (Curso curso : combinacion.getCursos()) {

                    for (Horario horario : curso.getHorarios()) {

                        dibujarBloque(
                            dibujo,
                            curso,
                            horario,
                            anchoDia
                        );
                    }
                }
            }

            dibujo.dispose();
        }

        private void dibujarBloque(
                Graphics2D dibujo,
                Curso curso,
                Horario horario,
                int anchoDia) {

            int dia = horario.getDia().getValue() - 1;

            int x = ANCHO_HORAS + dia * anchoDia + 2;
            int y = posicionY(horario.getInicio());

            int ancho = anchoDia - 4;

            int alto = Math.max(
                1,
                posicionY(horario.getFin()) - y
            );

            dibujo.setColor(obtenerColor(curso));
            dibujo.fillRect(x, y, ancho, alto);

            dibujo.setColor(Color.GRAY);
            dibujo.drawRect(x, y, ancho - 1, alto - 1);

            Graphics2D texto = (Graphics2D) dibujo.create();

            texto.clipRect(
                x + 3, y + 2,
                ancho - 6, Math.max(0, alto - 4)
            );

            texto.setColor(Color.BLACK);

            texto.setFont(
                getFont().deriveFont(Font.BOLD)
            );

            texto.drawString(
                curso.getCodigo(),
                x + 5,
                y + 15
            );

            texto.setFont(
                getFont().deriveFont(Font.PLAIN)
            );

            texto.drawString(
                "Grupo " + curso.getGrupo(),
                x + 5,
                y + 30
            );

            int siguienteY = dibujarNombre(
                texto,
                curso.getNombre(),
                x + 5,
                y + 45,
                ancho - 10
            );

            texto.drawString(
                horario.getInicio() + " - " + horario.getFin(),
                x + 5,
                siguienteY
            );

            texto.dispose();

            Rectangle rectangulo =
                new Rectangle(x, y, ancho, alto);

            bloques.put(
                rectangulo,
                curso.getCodigo()
                    + " - " + curso.getNombre()
                    + " | Grupo " + curso.getGrupo()
                    + " | " + horario.getInicio()
                    + " - " + horario.getFin()
            );
        }

        private int dibujarNombre(
                Graphics2D dibujo,
                String nombre,
                int x,
                int y,
                int anchoDisponible) {

            FontMetrics fuente = dibujo.getFontMetrics();

            String linea = "";

            for (String palabra : nombre.split("\\s+")) {

                String nuevaLinea = linea.isEmpty()
                    ? palabra
                    : linea + " " + palabra;

                if (!linea.isEmpty()
                        && fuente.stringWidth(nuevaLinea)
                            > anchoDisponible) {

                    dibujo.drawString(linea, x, y);

                    y += fuente.getHeight();
                    linea = palabra;

                } else {

                    linea = nuevaLinea;
                }
            }

            if (!linea.isEmpty()) {

                dibujo.drawString(linea, x, y);
                y += fuente.getHeight();
            }

            return y;
        }

        @Override
        public String getToolTipText(MouseEvent evento) {

            for (Map.Entry<Rectangle, String> bloque
                    : bloques.entrySet()) {

                if (bloque.getKey().contains(evento.getPoint())) {
                    return bloque.getValue();
                }
            }

            return null;
        }
    }
}