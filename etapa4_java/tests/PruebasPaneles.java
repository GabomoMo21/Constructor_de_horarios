package tests;

import modelo.Combinacion;
import modelo.Contratos;
import modelo.Curso;
import modelo.Horario;
import vista.PanelResumen;
import vista.PanelCombinaciones;
import vista.PanelOrdenamiento;
import vista.PanelHorario;

import javax.swing.*;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class PruebasPaneles {

    private static int aprobadas = 0;

    private static final Combinacion VALIDA = new Combinacion(
        1, 0, List.of(), true, null, null, null, null, null
    );
    private static final Combinacion RECHAZADA = new Combinacion(
        2, 0, List.of(), false, "Límite por área",
        "Límite de créditos excedido.", null, null, null
    );
    private static final Combinacion SIN_RAZON = new Combinacion(
        3, 0, List.of(), false, null, null, null, null, null
    );

    private static void verificar(boolean condicion, String nombre) {
        if (!condicion) {
            throw new AssertionError(nombre);
        }
        aprobadas++;
        System.out.println("[OK] " + nombre);
    }

    private static <T extends Component> T buscar(Container contenedor, Class<T> tipo) {
        for (Component componente : contenedor.getComponents()) {
            if (tipo.isInstance(componente)) {
                return tipo.cast(componente);
            }
            if (componente instanceof Container) {
                T encontrado = buscar((Container) componente, tipo);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    private static Contratos.EstadoVista estado(List<Combinacion> lista,
            Combinacion seleccionada, String criterio) {
        return new Contratos.EstadoVista(lista, seleccionada, criterio);
    }

    private static void probarResumen() {
        PanelResumen panel = new PanelResumen();
        JTextArea razon = buscar(panel, JTextArea.class);
        List<Combinacion> lista = List.of(VALIDA, RECHAZADA, SIN_RAZON);

        panel.actualizar(estado(lista, VALIDA, "Prueba"));
        verificar(razon.getText().equals("Ninguna"), "Resumen de combinación válida");

        panel.actualizar(estado(lista, RECHAZADA, "Prueba"));
        verificar(razon.getText().contains("Límite por área")
            && razon.getText().contains("Límite de créditos excedido."),
            "Resumen de combinación rechazada");

        panel.actualizar(estado(lista, SIN_RAZON, "Prueba"));
        verificar(razon.getText().equals("Sin razón especificada"),
            "Combinación rechazada sin razón");

        panel.actualizar(estado(lista, null, "Prueba"));
        verificar(razon.getText().isEmpty(), "Resumen sin selección");
    }

    private static void probarCombinaciones() {
        PanelCombinaciones panel = new PanelCombinaciones();
        JList<?> lista = buscar(panel, JList.class);
        int[] seleccion = {0};
        int[] eventos = {0};

        panel.setAccionSeleccion(id -> {
            seleccion[0] = id;
            eventos[0]++;
        });

        panel.actualizar(estado(List.of(VALIDA, RECHAZADA), null, "Prueba"));
        verificar(lista.getModel().getSize() == 2, "Carga de combinaciones");

        lista.setSelectedIndex(1);
        verificar(seleccion[0] == 2 && eventos[0] == 1,
            "Comunicación de la selección");

        panel.actualizar(estado(List.of(RECHAZADA, VALIDA), RECHAZADA, "Prueba"));
        verificar(lista.getSelectedIndex() == 0 && lista.getSelectedValue() == RECHAZADA,
            "Conservar selección al cambiar el orden");
        verificar(eventos[0] == 1, "Actualización sin eventos adicionales");

        panel.actualizar(estado(List.of(), null, "Prueba"));
        verificar(lista.getModel().getSize() == 0 && lista.getSelectedIndex() == -1,
            "Lista de combinaciones vacía");
    }

    private static void probarDistribucionLista() {
        PanelCombinaciones panel = new PanelCombinaciones();
        @SuppressWarnings("unchecked")
        JList<Combinacion> lista = (JList<Combinacion>) buscar(panel, JList.class);
        Combinacion balance = new Combinacion(5, 0, List.of(), false,
            "balance", "Ingeniería Ambiental supera el máximo de 70% de créditos.",
            null, null, null);
        panel.actualizar(estado(List.of(VALIDA, balance, SIN_RAZON), null, "Prueba"));
        lista.setSize(220, 500);
        ListCellRenderer<? super Combinacion> renderer = lista.getCellRenderer();
        JPanel celda = (JPanel) renderer.getListCellRendererComponent(lista, balance, 1, true, false);
        JLabel titulo = buscar(celda, JLabel.class);
        JPanel motivo = (JPanel) celda.getComponent(1);
        JTextArea regla = (JTextArea) motivo.getComponent(0);
        JTextArea detalle = (JTextArea) motivo.getComponent(1);
        int altoRechazada = celda.getPreferredSize().height;
        verificar(titulo.getText().equals("Combinación 5 - Rechazada")
            && regla.getText().equals("Balance") && detalle.getLineWrap()
            && detalle.getText().equals(balance.getDetalleRechazo())
            && motivo.getInsets().left > 0 && motivo.isVisible(),
            "Separación y sangría de la razón de rechazo");
        verificar(celda.getBackground().equals(lista.getSelectionBackground())
            && detalle.getForeground().equals(lista.getSelectionForeground()),
            "Colores de selección conservados en la lista");
        verificar(detalle.getPreferredSize().height > detalle.getFontMetrics(detalle.getFont()).getHeight()
            && lista.getCellBounds(1, 1).height >= altoRechazada,
            "Texto largo ajustado sin recortar la celda");
        renderer.getListCellRendererComponent(lista, VALIDA, 0, false, false);
        verificar(!motivo.isVisible() && celda.getPreferredSize().height < altoRechazada,
            "Combinación válida sin espacio de rechazo");
        renderer.getListCellRendererComponent(lista, SIN_RAZON, 2, false, false);
        verificar(motivo.isVisible() && !regla.isVisible()
            && detalle.isVisible() && detalle.getText().equals("Sin razón especificada"),
            "Lista rechazada sin razón especificada");
    }

    private static Contratos.CriterioOrden criterio(String nombre) {
        return new Contratos.CriterioOrden() {
            @Override
            public String getNombre() {
                return nombre;
            }
            @Override
            public int compare(Combinacion a, Combinacion b) {
                return 0;
            }
        };
    }

    private static void probarOrdenamiento() {
        PanelOrdenamiento panel = new PanelOrdenamiento();
        JComboBox<?> selector = buscar(panel, JComboBox.class);
        Contratos.CriterioOrden primero = criterio("Primer criterio");
        Contratos.CriterioOrden segundo = criterio("Segundo criterio");
        int[] eventos = {0};

        panel.setAccionCriterio(c -> eventos[0]++);
        panel.setCriterios(List.of(primero, segundo));
        verificar(selector.getItemCount() == 2, "Carga de criterios");

        panel.actualizar(estado(List.of(), null, primero.getNombre()));
        verificar(selector.getSelectedItem() == primero && eventos[0] == 0,
            "Sincronización del criterio activo");

        selector.setSelectedIndex(1);
        verificar(selector.getSelectedItem() == segundo && eventos[0] == 1,
            "Comunicación del cambio de criterio");
    }

    private static BufferedImage dibujar(JComponent componente) {
        componente.setSize(componente.getPreferredSize());
        BufferedImage imagen = new BufferedImage(componente.getWidth(),
            componente.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D dibujo = imagen.createGraphics();
        componente.paint(dibujo);
        dibujo.dispose();
        return imagen;
    }

    private static String consultarBloque(JComponent cuadricula, int x, int y) {
        MouseEvent evento = new MouseEvent(cuadricula, MouseEvent.MOUSE_MOVED,
            System.currentTimeMillis(), 0, x, y, 0, false);
        return cuadricula.getToolTipText(evento);
    }

    private static void acomodar(JScrollPane desplazamiento, int ancho, int alto) {
        desplazamiento.setSize(ancho, alto);
        // La segunda pasada permite comprobar el ajuste tras mostrar u ocultar las barras.
        for (int i = 0; i < 2; i++) {
            desplazamiento.doLayout();
            desplazamiento.getViewport().doLayout();
            desplazamiento.getColumnHeader().doLayout();
            desplazamiento.getRowHeader().doLayout();
        }
    }

    private static void probarHorario() {
        PanelHorario panel = new PanelHorario();

        Curso curso = new Curso("Ingeniería en Computadores", "CE9999",
            "Curso de prueba con un nombre bastante extenso", 1, 3, "Computación",
            List.of(
                new Horario(DayOfWeek.MONDAY, LocalTime.of(6, 15), LocalTime.of(6, 45)),
                new Horario(DayOfWeek.SUNDAY, LocalTime.of(22, 30), LocalTime.of(23, 0))
            ));
        Curso otro = new Curso("Ingeniería en Computadores", "CE9998",
            "Otro curso", 1, 3, "Computación", List.of(
                new Horario(DayOfWeek.TUESDAY, LocalTime.of(6, 15), LocalTime.of(6, 45))
            ));
        Combinacion combinacion = new Combinacion(4, 6, List.of(curso, otro), true,
            null, null, null, null, null);

        JScrollPane desplazamiento = buscar(panel, JScrollPane.class);
        JComponent cuadricula = (JComponent) desplazamiento.getViewport().getView();
        panel.actualizar(estado(List.of(combinacion), combinacion, "Prueba"));
        BufferedImage imagen = dibujar(cuadricula);

        int ancho = cuadricula.getWidth() - 1;
        int altoHora = (cuadricula.getHeight() - 1) / 17;
        int xLunes = ancho / 14;
        int xDomingo = ancho * 13 / 14;
        int yLunes = altoHora / 2;
        int yDomingo = 16 * altoHora + 3 * altoHora / 4;

        String lunes = consultarBloque(cuadricula, xLunes, yLunes);
        verificar(lunes != null && lunes.contains("Curso de Prueba con un Nombre Bastante Extenso"),
            "Bloque temprano y nombre completo");

        String domingo = consultarBloque(cuadricula, xDomingo, yDomingo);
        verificar(domingo != null && domingo.contains("22:30 - 23:00"),
            "Bloque nocturno en domingo cuando los datos lo requieren");

        int colorLunes = imagen.getRGB(5, altoHora / 4 + 2);
        int colorDomingo = imagen.getRGB(6 * ancho / 7 + 5, 16 * altoHora + altoHora / 2 + 2);
        int colorMartes = imagen.getRGB(ancho / 7 + 5, altoHora / 4 + 2);
        verificar(colorLunes == colorDomingo, "Mismo color para el mismo curso");
        verificar(colorLunes != colorMartes, "Colores distintos para cursos diferentes");

        verificar(desplazamiento.getColumnHeader() != null
            && desplazamiento.getRowHeader() != null, "Encabezados independientes de la cuadrícula");

        acomodar(desplazamiento, 400, 300);
        desplazamiento.getViewport().setViewPosition(new Point(30, 100));
        Point vista = desplazamiento.getViewport().getViewPosition();
        Point dias = desplazamiento.getColumnHeader().getViewPosition();
        Point horas = desplazamiento.getRowHeader().getViewPosition();
        verificar(vista.x == 30 && vista.y == 100
            && dias.x == vista.x && dias.y == 0
            && horas.x == 0 && horas.y == vista.y,
            "Encabezados fijos al desplazar el horario");

        acomodar(desplazamiento, 750, 350);
        verificar(cuadricula.getWidth() == desplazamiento.getViewport().getExtentSize().width
            && !desplazamiento.getHorizontalScrollBar().isVisible(),
            "Cuadrícula ajustada al ancho disponible");

        Curso cursoViernes = new Curso("Ingeniería en Computadores", "CE9997",
            "Curso del viernes", 1, 3, "Computación", List.of(
                new Horario(DayOfWeek.FRIDAY, LocalTime.of(8, 30), LocalTime.of(10, 20))
            ));
        Combinacion entreSemana = new Combinacion(5, 3, List.of(cursoViernes), true,
            null, null, null, null, null);
        panel.actualizar(estado(List.of(entreSemana), entreSemana, "Prueba"));
        dibujar(cuadricula);

        int anchoEntreSemana = cuadricula.getWidth() - 1;
        verificar(anchoEntreSemana * 7 == ancho * 5,
            "Regresar a cinco días cuando no hay clases de fin de semana");

        int xViernes = anchoEntreSemana * 9 / 10;
        int yViernes = 2 * ((cuadricula.getHeight() - 1) / 15);
        String viernes = consultarBloque(cuadricula, xViernes, yViernes);
        verificar(viernes != null && viernes.contains("08:30 - 10:20"),
            "Ubicar viernes en la última columna de la semana habitual");

        panel.actualizar(estado(List.of(), null, "Prueba"));
        dibujar(cuadricula);
        verificar(consultarBloque(cuadricula, xLunes, yLunes) == null
            && consultarBloque(cuadricula, xViernes, yViernes) == null
            && cuadricula.getWidth() - 1 == anchoEntreSemana,
            "Eliminar bloques cuando no hay selección");
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            probarResumen();
            probarCombinaciones();
            probarDistribucionLista();
            probarOrdenamiento();
            probarHorario();
            System.out.println();
            System.out.println("Pruebas aprobadas: " + aprobadas);
        });
    }
}
