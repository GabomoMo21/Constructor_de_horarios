package vista;

import javax.swing.*;
import java.awt.*;

public class PanelHorario extends JPanel {

    private static final String[] DIAS = {
        "Lunes",
        "Martes",
        "Miércoles",
        "Jueves",
        "Viernes",
        "Sábado",
        "Domingo"
    };

    private static final int HORA_INICIO = 7;
    private static final int HORA_FIN = 22;

    private static final int ANCHO_HORAS = 60;
    private static final int ANCHO_DIA = 105;
    private static final int ALTO_ENCABEZADO = 30;
    private static final int ALTO_HORA = 72;

    public PanelHorario() {

        setLayout(new BorderLayout());

        setBorder(BorderFactory.createTitledBorder(
            "Horario semanal"
        ));

        Cuadricula cuadricula = new Cuadricula();

        JScrollPane desplazamiento =
            new JScrollPane(cuadricula);

        desplazamiento.getVerticalScrollBar()
            .setUnitIncrement(24);

        add(desplazamiento, BorderLayout.CENTER);
    }

    private class Cuadricula extends JPanel {

        public Cuadricula() {

            setBackground(Color.WHITE);

            int ancho = ANCHO_HORAS
                + DIAS.length * ANCHO_DIA + 1;

            int alto = ALTO_ENCABEZADO
                + (HORA_FIN - HORA_INICIO) * ALTO_HORA + 1;

            setPreferredSize(new Dimension(ancho, alto));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D dibujo = (Graphics2D) g.create();

            int anchoDia = (getWidth() - ANCHO_HORAS - 1)
                / DIAS.length;

            int anchoTotal = ANCHO_HORAS
                + DIAS.length * anchoDia;

            int altoTotal = ALTO_ENCABEZADO
                + (HORA_FIN - HORA_INICIO) * ALTO_HORA;

            dibujo.setColor(new Color(220, 220, 220));

            dibujo.fillRect(
                0, 0, anchoTotal, ALTO_ENCABEZADO
            );

            dibujo.setColor(new Color(240, 240, 240));

            dibujo.fillRect(
                0, ALTO_ENCABEZADO,
                ANCHO_HORAS,
                altoTotal - ALTO_ENCABEZADO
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

            for (int hora = HORA_INICIO;
                    hora <= HORA_FIN; hora++) {

                int y = ALTO_ENCABEZADO
                    + (hora - HORA_INICIO) * ALTO_HORA;

                dibujo.setColor(Color.GRAY);
                dibujo.drawLine(0, y, anchoTotal, y);

                if (hora < HORA_FIN) {

                    dibujo.setColor(Color.BLACK);

                    dibujo.drawString(
                        String.format("%02d:00", hora),
                        10,
                        y + 15
                    );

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

            dibujo.dispose();
        }
    }
}