
package prototipo.sistema.contable.interfaces;

import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.util.ArrayList;
import java.util.List;

public class ImpresionReportes {

    public static void imprimirTabla(
        JTable tabla,
        String titulo,
        String descripcion,
        String resumen) {

    if (tabla == null || tabla.getColumnCount() == 0) {
        JOptionPane.showMessageDialog(null,
                "No existe información para imprimir.",
                "Impresión", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    if (tabla.getRowCount() == 0) {
        JOptionPane.showMessageDialog(null,
                "No hay registros para imprimir.",
                "Impresión", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    int nCol = tabla.getColumnCount();

    String[] columnas = new String[nCol];
    double[] pesos = new double[nCol];
    List<String[]> filas = new ArrayList<>();

    // El ancho de cada columna depende de lo largo de su contenido.
    for (int c = 0; c < nCol; c++) {
        columnas[c] = tabla.getColumnName(c);
        pesos[c] = Math.min(columnas[c].length(), 12);
    }

    for (int f = 0; f < tabla.getRowCount(); f++) {
        String[] fila = new String[nCol];
        for (int c = 0; c < nCol; c++) {
            fila[c] = valorCelda(tabla, f, c);
            pesos[c] = Math.max(pesos[c], Math.min(fila[c].length(), 40));
        }
        filas.add(fila);
    }

    double suma = 0;
    for (int c = 0; c < nCol; c++) {
        pesos[c] = Math.max(pesos[c], 6);
        suma += pesos[c];
    }

    double[] proporciones = new double[nCol];
    for (int c = 0; c < nCol; c++) {
        proporciones[c] = pesos[c] / suma;
    }

    ReporteTabular reporte = new ReporteTabular(
            titulo, descripcion, resumen,
            columnas, proporciones, filas
    );

    // Más de 6 columnas: hoja horizontal.
    abrirVistaPrevia(reporte, nCol > 6);
}
    
    
public static void imprimirCatalogoCuentas(JTable tablaOriginal) {

    if (tablaOriginal == null || tablaOriginal.getRowCount() == 0) {
        JOptionPane.showMessageDialog(null, "No hay cuentas para imprimir.",
                "Catálogo de cuentas", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    List<String[]> filas = new ArrayList<>();

    for (int i = 0; i < tablaOriginal.getRowCount(); i++) {

        String identificacion =
                "Número: " + valorCelda(tablaOriginal, i, 0)
                + "\nDescripción: " + valorCelda(tablaOriginal, i, 1);

        String clasificacion =
                "Tipo: " + valorCelda(tablaOriginal, i, 2)
                + "\nNivel: " + valorCelda(tablaOriginal, i, 3)
                + "\nCuenta padre: " + valorCelda(tablaOriginal, i, 4)
                + "\nGrupo: " + valorCelda(tablaOriginal, i, 5);

        String informacion =
                "Débito: RD$ " + valorCelda(tablaOriginal, i, 6)
                + "\nCrédito: RD$ " + valorCelda(tablaOriginal, i, 7)
                + "\nBalance: RD$ " + valorCelda(tablaOriginal, i, 8)
                + "\nEstado: " + valorCelda(tablaOriginal, i, 9);

        filas.add(new String[]{identificacion, clasificacion, informacion});
    }

    ReporteTabular reporte = new ReporteTabular(
            "CATÁLOGO DE CUENTAS",
            "Listado de cuentas contables registradas",
            "Total de cuentas: " + tablaOriginal.getRowCount(),
            new String[]{"IDENTIFICACIÓN DE LA CUENTA", "CLASIFICACIÓN",
                         "INFORMACIÓN CONTABLE"},
            new double[]{0.30, 0.30, 0.40},
            filas
    );

    abrirVistaPrevia(reporte, false);
}

private static void abrirVistaPrevia(Printable documento, boolean horizontal) {
    try {
        PrinterJob trabajo = PrinterJob.getPrinterJob();
        trabajo.setJobName("CONSULT - Reporte");

        PageFormat formato = trabajo.defaultPage();
        formato.setOrientation(
                horizontal ? PageFormat.LANDSCAPE : PageFormat.PORTRAIT);

        trabajo.setPrintable(documento, formato);

        new VistaPreviaReportes(documento, trabajo, formato).setVisible(true);

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(null,
                "No se pudo preparar el reporte:\n" + ex.getMessage(),
                "Error de impresión", JOptionPane.ERROR_MESSAGE);
    }
}

private static String valorCelda(
        JTable tabla,
        int fila,
        int columna) {

    Object valor = tabla.getValueAt(fila, columna);

    return valor == null ? "" : valor.toString();
}

}
