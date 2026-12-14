package prototipo.sistema.contable.interfaces;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReporteTabular implements Printable {

    private static final Color MORADO = new Color(90, 48, 73);
    private static final Color TEXTO = new Color(56, 36, 50);
    private static final Color LINEA = new Color(221, 198, 207);

    private static final Font F_TITULO = new Font("SansSerif", Font.BOLD, 14);
    private static final Font F_SUB = new Font("SansSerif", Font.PLAIN, 9);
    private static final Font F_ENC = new Font("SansSerif", Font.BOLD, 9);
    private static final Font F_CELDA = new Font("SansSerif", Font.PLAIN, 9);

    private static final int PAD = 5;

    private final String titulo, descripcion, resumen, fecha;
    private final String[] columnas;
    private final double[] proporciones;
    private final List<String[]> filas;

    // Datos calculados al paginar.
    private List<List<List<String>>> celdas;
    private List<List<String>> lineasEncabezado;
    private List<String> lineasDescripcion;
    private List<String> lineasResumen;
    private double[] altosFila;
    private double[] anchosCol;
    private double altoEncabezado;   // título + criterios + encabezado de tabla
    private double altoEncTabla;
    private double altoPie;
    private List<int[]> paginas;
    private double anchoCache = -1, altoCache = -1;

    public ReporteTabular(String titulo, String descripcion, String resumen,
                          String[] columnas, double[] proporciones,
                          List<String[]> filas) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.resumen = resumen;
        this.columnas = columnas;
        this.proporciones = proporciones;
        this.filas = filas;
        this.fecha = new SimpleDateFormat("dd/MM/yyyy hh:mm a")
                .format(new Date());
    }

    // ---------- Paginación ----------
    private void paginar(double ancho, double alto) {

        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D gm = img.createGraphics();
        FontMetrics fmCelda = gm.getFontMetrics(F_CELDA);
        FontMetrics fmEnc = gm.getFontMetrics(F_ENC);
        FontMetrics fmTitulo = gm.getFontMetrics(F_TITULO);
        FontMetrics fmSub = gm.getFontMetrics(F_SUB);
        gm.dispose();

        anchosCol = new double[columnas.length];
        for (int c = 0; c < columnas.length; c++) {
            anchosCol[c] = proporciones[c] * ancho;
        }

        int lh = fmCelda.getHeight();

        // Filas.
        celdas = new ArrayList<>();
        altosFila = new double[filas.size()];

        for (int f = 0; f < filas.size(); f++) {
            List<List<String>> fila = new ArrayList<>();
            int maxLineas = 1;
            for (int c = 0; c < columnas.length; c++) {
                String texto = c < filas.get(f).length && filas.get(f)[c] != null
                        ? filas.get(f)[c] : "";
                List<String> lineas = ajustar(texto, fmCelda, anchosCol[c] - 2 * PAD);
                fila.add(lineas);
                maxLineas = Math.max(maxLineas, lineas.size());
            }
            celdas.add(fila);
            altosFila[f] = maxLineas * lh + 2 * PAD;
        }

        // Encabezados de columnas (con ajuste de texto).
        lineasEncabezado = new ArrayList<>();
        int maxEnc = 1;
        for (int c = 0; c < columnas.length; c++) {
            List<String> l = ajustar(columnas[c], fmEnc, anchosCol[c] - 2 * PAD);
            lineasEncabezado.add(l);
            maxEnc = Math.max(maxEnc, l.size());
        }
        altoEncTabla = maxEnc * fmEnc.getHeight() + 2 * PAD;

        // Criterios y resumen (con ajuste de texto).
        lineasDescripcion = ajustar(descripcion == null ? "" : descripcion,
                fmSub, ancho);
        lineasResumen = ajustar(resumen == null ? "" : resumen, fmSub, ancho);

        altoPie = (lineasResumen.size() + 1) * fmSub.getHeight() + 8;

        altoEncabezado = fmTitulo.getHeight()          // título
                + fmSub.getHeight()                    // marca
                + fmSub.getHeight() * (lineasDescripcion.size() + 1) // criterios + fecha
                + 14
                + altoEncTabla;

        // Reparto de filas por página.
        paginas = new ArrayList<>();
        int inicio = 0;
        double y = altoEncabezado;

        for (int f = 0; f < filas.size(); f++) {
            if (y + altosFila[f] > alto - altoPie && f > inicio) {
                paginas.add(new int[]{inicio, f});
                inicio = f;
                y = altoEncabezado;
            }
            y += altosFila[f];
        }
        paginas.add(new int[]{inicio, filas.size()});

        anchoCache = ancho;
        altoCache = alto;
    }

    private List<String> ajustar(String texto, FontMetrics fm, double max) {
        List<String> salida = new ArrayList<>();
        for (String parrafo : texto.split("\n", -1)) {
            StringBuilder linea = new StringBuilder();
            for (String palabra : parrafo.split(" ")) {
                String prueba = linea.length() == 0
                        ? palabra : linea + " " + palabra;
                if (linea.length() == 0 || fm.stringWidth(prueba) <= max) {
                    linea = new StringBuilder(prueba);
                } else {
                    salida.add(linea.toString());
                    linea = new StringBuilder(palabra);
                }
            }
            salida.add(linea.toString());
        }
        return salida;
    }

    // ---------- Dibujo ----------
    @Override
    public int print(Graphics g, PageFormat pf, int numeroPagina) {

        double ancho = pf.getImageableWidth();
        double alto = pf.getImageableHeight();

        if (paginas == null || ancho != anchoCache || alto != altoCache) {
            paginar(ancho, alto);
        }

        if (numeroPagina >= paginas.size()) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int y = 0;

        // Marca del sistema.
        g2.setFont(F_ENC);
        g2.setColor(MORADO);
        FontMetrics fmM = g2.getFontMetrics();
        y += fmM.getAscent();
        g2.drawString("CONSULT - SISTEMA CONTABLE", 0, y);
        y += fmM.getDescent();

        // Título del reporte.
        g2.setFont(F_TITULO);
        FontMetrics fmT = g2.getFontMetrics();
        y += fmT.getAscent();
        g2.drawString(titulo, 0, y);
        y += fmT.getDescent() + 2;

        // Criterios y fecha.
        g2.setColor(TEXTO);
        g2.setFont(F_SUB);
        FontMetrics fmS = g2.getFontMetrics();
        for (String linea : lineasDescripcion) {
            y += fmS.getHeight();
            g2.drawString(linea, 0, y);
        }
        y += fmS.getHeight();
        g2.drawString("Fecha de emisión: " + fecha, 0, y);
        y += 10;

        // Encabezados de la tabla.
        g2.setFont(F_ENC);
        FontMetrics fmE = g2.getFontMetrics();

        g2.setColor(MORADO);
        g2.fillRect(0, y, (int) ancho, (int) altoEncTabla);
        g2.setColor(Color.WHITE);

        double x = 0;
        for (int c = 0; c < columnas.length; c++) {
            int yl = y + PAD + fmE.getAscent();
            for (String linea : lineasEncabezado.get(c)) {
                g2.drawString(linea, (int) x + PAD, yl);
                yl += fmE.getHeight();
            }
            x += anchosCol[c];
        }
        y += (int) altoEncTabla;

        // Filas.
        g2.setFont(F_CELDA);
        FontMetrics fmC = g2.getFontMetrics();
        int[] rango = paginas.get(numeroPagina);

        for (int f = rango[0]; f < rango[1]; f++) {
            x = 0;
            g2.setColor(TEXTO);
            for (int c = 0; c < columnas.length; c++) {
                int yl = y + PAD + fmC.getAscent();
                for (String linea : celdas.get(f).get(c)) {
                    g2.drawString(linea, (int) x + PAD, yl);
                    yl += fmC.getHeight();
                }
                x += anchosCol[c];
            }
            y += (int) altosFila[f];

            g2.setColor(LINEA);
            g2.setStroke(new BasicStroke(0.5f));
            g2.drawLine(0, y, (int) ancho, y);
        }

        // Pie de página: resumen (varias líneas) + número de página.
        g2.setFont(F_SUB);
        g2.setColor(TEXTO);
        FontMetrics fmP = g2.getFontMetrics();

        int yPie = (int) (alto - altoPie) + fmP.getAscent() + 4;
        g2.setColor(LINEA);
        g2.drawLine(0, yPie - fmP.getAscent() - 2, (int) ancho,
                yPie - fmP.getAscent() - 2);
        g2.setColor(TEXTO);

        for (String linea : lineasResumen) {
            g2.drawString(linea, 0, yPie);
            yPie += fmP.getHeight();
        }

        String pag = "Página " + (numeroPagina + 1) + " de " + paginas.size();
        g2.drawString(pag, (int) (ancho - fmP.stringWidth(pag)), yPie);

        g2.dispose();
        return PAGE_EXISTS;
    }
}