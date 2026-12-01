package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import modelo.Contratos;

public class VentanaPrincipal extends JFrame {

    private final PanelResumen panelResumen;
    private final PanelCombinaciones panelCombinaciones;
    private final PanelOrdenamiento panelOrdenamiento;
    private final PanelHorario panelHorario;

    public VentanaPrincipal(
            Contratos.EstadoAplicacion controlador,
            List<Contratos.CriterioOrden> criterios) {

        configurarApariencia();

        setTitle("CEmestre - Constructor de horarios");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setIconImage(crearIcono());

        JPanel contenido = new JPanel(
            new BorderLayout(8, 8)
        );

        contenido.setBorder(new EmptyBorder(8, 8, 8, 8));

        setContentPane(contenido);

        panelResumen = new PanelResumen();
        panelCombinaciones = new PanelCombinaciones();
        panelOrdenamiento = new PanelOrdenamiento();
        panelHorario = new PanelHorario();

        contenido.add(panelResumen, BorderLayout.SOUTH);
        contenido.add(panelCombinaciones, BorderLayout.WEST);
        contenido.add(panelOrdenamiento, BorderLayout.NORTH);
        contenido.add(panelHorario, BorderLayout.CENTER);

        SwingUtilities.updateComponentTreeUI(this);

        setSize(1000, 650);
        setLocationRelativeTo(null);

        panelOrdenamiento.setCriterios(criterios);

        panelCombinaciones.setAccionSeleccion(
            controlador::seleccionarCombinacion
        );

        panelOrdenamiento.setAccionCriterio(
            controlador::cambiarCriterio
        );

        List<Contratos.Observador> observadores = List.of(
            panelCombinaciones,
            panelResumen,
            panelOrdenamiento,
            panelHorario
        );

        for (Contratos.Observador observador : observadores) {
            controlador.agregarObservador(observador);
        }

        Contratos.EstadoVista estadoInicial =
            controlador.getEstado();

        for (Contratos.Observador observador : observadores) {
            observador.actualizar(estadoInicial);
        }

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosed(WindowEvent evento) {

                for (Contratos.Observador observador : observadores) {
                    controlador.quitarObservador(observador);
                }
            }
        });
    }

    private void configurarApariencia() {

        try {

            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );

        } catch (Exception e) {

            System.err.println(
                "No se pudo aplicar el estilo del sistema."
            );
        }
    }

    private BufferedImage crearIcono() {

        BufferedImage icono = new BufferedImage(
            64, 64, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = icono.createGraphics();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(Color.WHITE);
        g.fillOval(3, 3, 58, 58);

        g.setColor(new Color(52, 73, 94));
        g.setStroke(new BasicStroke(5));
        g.drawOval(3, 3, 58, 58);

        g.drawLine(32, 8, 32, 13);
        g.drawLine(51, 32, 56, 32);
        g.drawLine(32, 51, 32, 56);
        g.drawLine(8, 32, 13, 32);

        g.drawLine(32, 32, 45, 40);
        g.drawLine(32, 32, 32, 11);

        g.fillOval(29, 29, 6, 6);

        g.dispose();

        return icono;
    }
}