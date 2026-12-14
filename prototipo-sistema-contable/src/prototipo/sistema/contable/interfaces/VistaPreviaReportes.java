
package prototipo.sistema.contable.interfaces;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

public class VistaPreviaReportes extends JFrame {

    private static final Color MORADO =
            new Color(90, 48, 73);

    private static final Color FONDO =
            new Color(245, 241, 235);

    private PrinterJob trabajoImpresion;
    private PageFormat formatoPagina;
    private Printable documento;

    private List<BufferedImage> paginas;

    private JLabel lblPagina;
    private JLabel lblNumeroPagina;

    private JButton btnAnterior;
    private JButton btnSiguiente;
    private JButton btnAcercar;
    private JButton btnAlejar;
    private JButton btnImprimir;

    private int paginaActual = 0;
    private double zoom = 0.70;

    public VistaPreviaReportes(
            Printable documento,
            PrinterJob trabajoImpresion,
            PageFormat formatoPagina) {

        this.documento = documento;
        this.trabajoImpresion = trabajoImpresion;
        this.formatoPagina = formatoPagina;

        this.paginas = new ArrayList<>();

        configurarVentana();
        crearComponentes();
        generarPaginas();
        actualizarVista();
    }

    private void configurarVentana() {

        setTitle("Vista previa - CONSULT");
        setSize(1050, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(
                WindowConstants.DISPOSE_ON_CLOSE
        );

        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout(10, 10));
    }

    private void crearComponentes() {

        JPanel pnlHerramientas = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 12)
        );

        pnlHerramientas.setBackground(Color.WHITE);
        pnlHerramientas.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0,
                        new Color(221, 198, 207)
                )
        );

        btnAnterior = crearBoton("Anterior");
        btnSiguiente = crearBoton("Siguiente");
        btnAlejar = crearBoton("-");
        btnAcercar = crearBoton("+");
        btnImprimir = crearBoton("Imprimir");

        lblNumeroPagina = new JLabel();
        lblNumeroPagina.setForeground(MORADO);

        pnlHerramientas.add(btnAnterior);
        pnlHerramientas.add(lblNumeroPagina);
        pnlHerramientas.add(btnSiguiente);
        pnlHerramientas.add(btnAlejar);
        pnlHerramientas.add(btnAcercar);
        pnlHerramientas.add(btnImprimir);

        lblPagina = new JLabel(
                "",
                SwingConstants.CENTER
        );

        lblPagina.setVerticalAlignment(
                SwingConstants.TOP
        );

        lblPagina.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JScrollPane scroll = new JScrollPane(lblPagina);
        scroll.getViewport().setBackground(
                new Color(225, 222, 224)
        );

        add(pnlHerramientas, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnAnterior.addActionListener(e -> {
            if (paginaActual > 0) {
                paginaActual--;
                actualizarVista();
            }
        });

        btnSiguiente.addActionListener(e -> {
            if (paginaActual < paginas.size() - 1) {
                paginaActual++;
                actualizarVista();
            }
        });

        btnAcercar.addActionListener(e -> {
            zoom = Math.min(zoom + 0.10, 1.50);
            actualizarVista();
        });

        btnAlejar.addActionListener(e -> {
            zoom = Math.max(zoom - 0.10, 0.30);
            actualizarVista();
        });

        btnImprimir.addActionListener(e -> imprimirDocumento());
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setBackground(MORADO);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setPreferredSize(
                new Dimension(105, 35)
        );

        return boton;
    }

   
private void generarPaginas() {

    try {

        double escala = 96.0 / 72.0;

        int ancho = (int) Math.ceil(
                formatoPagina.getWidth() * escala
        );

        int alto = (int) Math.ceil(
                formatoPagina.getHeight() * escala
        );

        for (int numero = 0; numero < 500; numero++) {

            BufferedImage imagen = new BufferedImage(
                    ancho,
                    alto,
                    BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g2 = imagen.createGraphics();

            try {

                // Fondo blanco de la página.
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, ancho, alto);

                // Mejorar la calidad del texto y las líneas.
                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                );

                // Crear un gráfico independiente para la página.
                Graphics2D pagina = (Graphics2D) g2.create();

                pagina.scale(escala, escala);

                // Respetar los márgenes de impresión.
                pagina.translate(
                        formatoPagina.getImageableX(),
                        formatoPagina.getImageableY()
                );

                pagina.clipRect(
                        0,
                        0,
                        (int) formatoPagina.getImageableWidth(),
                        (int) formatoPagina.getImageableHeight()
                );

                int resultado = documento.print(
                        pagina,
                        formatoPagina,
                        numero
                );

                pagina.dispose();

                if (resultado == Printable.NO_SUCH_PAGE) {
                    break;
                }

                paginas.add(imagen);

            } finally {
                g2.dispose();
            }
        }

    } catch (PrinterException ex) {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo generar la vista previa:\n"
                + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}


    private void actualizarVista() {

        if (paginas.isEmpty()) {
            lblPagina.setText("No hay páginas para mostrar.");
            lblNumeroPagina.setText("0 / 0");
            return;
        }

        BufferedImage imagen = paginas.get(paginaActual);

        int ancho = (int) (imagen.getWidth() * zoom);
        int alto = (int) (imagen.getHeight() * zoom);

        Image imagenEscalada = imagen.getScaledInstance(
                ancho,
                alto,
                Image.SCALE_SMOOTH
        );

        lblPagina.setIcon(new ImageIcon(imagenEscalada));
        lblNumeroPagina.setText(
                "Página " + (paginaActual + 1)
                + " de " + paginas.size()
        );

        btnAnterior.setEnabled(paginaActual > 0);

        btnSiguiente.setEnabled(
                paginaActual < paginas.size() - 1
        );

        btnImprimir.setEnabled(!paginas.isEmpty());
    }

    private void imprimirDocumento() {

        try {

            if (trabajoImpresion.printDialog()) {

                trabajoImpresion.print();

                JOptionPane.showMessageDialog(
                        this,
                        "El reporte fue enviado a impresión.",
                        "CONSULT",
                        JOptionPane.INFORMATION_MESSAGE
                );

            }

        } catch (PrinterException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo imprimir el reporte:\n"
                    + ex.getMessage(),
                    "Error de impresión",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
