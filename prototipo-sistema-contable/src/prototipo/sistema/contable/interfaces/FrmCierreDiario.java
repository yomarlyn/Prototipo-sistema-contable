
package prototipo.sistema.contable.interfaces;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.io.IOException;
import prototipo.sistema.contable.datos.ArchivoTransacciones;
import javax.swing.JOptionPane;

import com.toedter.calendar.JDateChooser;
import java.awt.Cursor;

public class FrmCierreDiario extends JPanel {

    // ==========================================
    // COLORES DEL SISTEMA
    // ==========================================

    private final Color FONDO = new Color(245, 241, 234);
    private final Color MORADO = new Color(89, 51, 75);
    private final Color BOTON = new Color(140, 90, 120);
    private final Color BLANCO = Color.WHITE;
    private final Color TEXTO = new Color(40, 35, 38);
    private final Color BORDE = new Color(215, 207, 210);

    // ==========================================
    // COMPONENTES
    // ==========================================

    private JDateChooser fechaInicial;
    private JDateChooser fechaFinal;
    private javax.swing.JButton btnSalir;

    private JButton btnConsultar;
    private JButton btnProcesar;
    private boolean validandoFechas = false;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public FrmCierreDiario() {

        configurarPanel();
        inicializarComponentes();
        
        configurarValidacionFechas();
        

    }
    
    

    // ==========================================
    // CONFIGURACIÓN GENERAL
    // ==========================================

    private void configurarPanel() {

        setLayout(new BorderLayout());

        setBackground(FONDO);

        setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

    }

    // ==========================================
    // INICIALIZAR COMPONENTES
    // ==========================================

    private void inicializarComponentes() {

        JPanel pnlPrincipal = new JPanel(new BorderLayout(0, 20));
        pnlPrincipal.setBackground(FONDO);

        // ENCABEZADO
        pnlPrincipal.add(
                crearEncabezado(),
                BorderLayout.NORTH
        );

        // CONTENIDO CENTRAL
        pnlPrincipal.add(
                crearContenido(),
                BorderLayout.CENTER
        );

        // ACCIONES
        pnlPrincipal.add(
                crearPanelAcciones(),
                BorderLayout.SOUTH
        );

        add(pnlPrincipal, BorderLayout.CENTER);

    }

    // ==========================================
    // ENCABEZADO
    // ==========================================

    private JPanel crearEncabezado() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(FONDO);

        JLabel lblTitulo = new JLabel("Cierre diario");

        lblTitulo.setFont(
                new Font("SansSerif", Font.BOLD, 22)
        );

        lblTitulo.setForeground(MORADO);

        JLabel lblDescripcion = new JLabel(
                "Gestión y procesamiento de cierres contables"
        );

        lblDescripcion.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        lblDescripcion.setForeground(TEXTO);

        JPanel pnlTextos = new JPanel(
                new BorderLayout(0, 5)
        );

        pnlTextos.setBackground(FONDO);

        pnlTextos.add(lblTitulo, BorderLayout.NORTH);
        pnlTextos.add(lblDescripcion, BorderLayout.CENTER);

        panel.add(pnlTextos, BorderLayout.WEST);

        return panel;

    }

    // ==========================================
    // CONTENIDO CENTRAL
    // ==========================================

    private JPanel crearContenido() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(FONDO);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;

        gbc.weightx = 1;
        gbc.weighty = 0;

        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.anchor = GridBagConstraints.NORTH;

        gbc.insets = new Insets(10, 0, 10, 0);

        panel.add(
                crearPanelFechas(),
                gbc
        );

        // Espacio flexible para aprovechar la pantalla
        gbc.gridy = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;

        panel.add(new JPanel() {{
            setBackground(FONDO);
        }}, gbc);

        return panel;

    }

    // ==========================================
    // PANEL DE FECHAS
    // ==========================================

    private JPanel crearPanelFechas() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(BLANCO);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        new EmptyBorder(25, 30, 30, 30)
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // TÍTULO

        JLabel lblTitulo = new JLabel("Selección del período");

        lblTitulo.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        lblTitulo.setForeground(MORADO);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        panel.add(lblTitulo, gbc);

        // DESCRIPCIÓN

        JLabel lblDescripcion = new JLabel(
                "Seleccione el rango de fechas que desea incluir en el cierre."
        );

        lblDescripcion.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        lblDescripcion.setForeground(TEXTO);

        gbc.gridy = 1;

        panel.add(lblDescripcion, gbc);

        // ETIQUETAS

        gbc.gridy = 2;
        gbc.gridwidth = 1;

        panel.add(
                crearEtiqueta("Fecha inicial"),
                gbc
        );

        gbc.gridx = 1;

        panel.add(
                crearEtiqueta("Fecha final"),
                gbc
        );

        // CALENDARIOS

        fechaInicial = crearCalendario();

        gbc.gridx = 0;
        gbc.gridy = 3;

        panel.add(fechaInicial, gbc);

        fechaFinal = crearCalendario();

        gbc.gridx = 1;

        panel.add(fechaFinal, gbc);

        return panel;

    }

    // ==========================================
    // CREAR CALENDARIO
    // ==========================================

    private JDateChooser crearCalendario() {

        JDateChooser calendario = new JDateChooser();

        calendario.setDateFormatString("dd/MM/yyyy");

        calendario.setPreferredSize(
                new Dimension(300, 38)
        );

        calendario.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        calendario.setBackground(BLANCO);

        return calendario;

    }
    
    // ==========================================
// VALIDAR RANGO DE FECHAS
// ==========================================

private void configurarValidacionFechas() {

    fechaInicial.addPropertyChangeListener("date", e -> {

        if (!validandoFechas) {
            validarRangoFechas(true);
        }

    });

    fechaFinal.addPropertyChangeListener("date", e -> {

        if (!validandoFechas) {
            validarRangoFechas(false);
        }

    });

}

// ==========================================
// COMPROBAR QUE LA FECHA INICIAL
// NO SEA MAYOR QUE LA FECHA FINAL
// ==========================================

private void validarRangoFechas(boolean cambioInicial) {

    if (fechaInicial.getDate() == null
            || fechaFinal.getDate() == null) {
        return;
    }

    if (fechaInicial.getDate().after(fechaFinal.getDate())) {

        validandoFechas = true;

        if (cambioInicial) {
            fechaInicial.setDate(null);
        } else {
            fechaFinal.setDate(null);
        }

        validandoFechas = false;

        javax.swing.JOptionPane.showMessageDialog(
                this,
                "La fecha inicial no puede ser mayor que la fecha final.",
                "Rango de fechas inválido",
                javax.swing.JOptionPane.WARNING_MESSAGE
        );

    }

}

    // ==========================================
    // PANEL DE ACCIONES
    // ==========================================

    private JPanel crearPanelAcciones() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 5)
        );

        panel.setBackground(FONDO);

        btnProcesar = crearBoton("Procesar cierre");

btnProcesar.addActionListener(e -> procesarCierre());

panel.add(btnProcesar);

        return panel;

    }
    
    // ==========================================
// PROCESAR CIERRE DIARIO
// ==========================================

private void procesarCierre() {

    // Verificar que se hayan seleccionado ambas fechas.
    if (fechaInicial.getDate() == null
            || fechaFinal.getDate() == null) {

        JOptionPane.showMessageDialog(
                this,
                "Debe seleccionar la fecha inicial y la fecha final.",
                "Fechas requeridas",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    // Validar nuevamente el rango antes de procesar.
    if (fechaInicial.getDate().after(fechaFinal.getDate())) {

        JOptionPane.showMessageDialog(
                this,
                "La fecha inicial no puede ser mayor que la fecha final.",
                "Rango inválido",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    // Solicitar confirmación.
    int confirmar = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro de que desea procesar el cierre "
            + "del período seleccionado?",
            "Confirmar cierre diario",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
    );

    if (confirmar != JOptionPane.YES_OPTION) {
        return;
    }

    try {

        ArchivoTransacciones archivo = new ArchivoTransacciones();

        int procesadas = archivo.procesarCierre(
                fechaInicial.getDate(),
                fechaFinal.getDate()
        );

        if (procesadas > 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "El cierre diario se realizó correctamente.\n\n"
                    + "Transacciones procesadas: " + procesadas,
                    "Cierre completado",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se encontraron transacciones pendientes "
                    + "dentro del período seleccionado.",
                    "Sin transacciones pendientes",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

    } catch (IOException e) {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo procesar el cierre:\n" + e.getMessage(),
                "Error en el cierre",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

    // ==========================================
    // CREAR BOTÓN
    // ==========================================

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        boton.setForeground(BLANCO);

        boton.setBackground(BOTON);

        boton.setFocusPainted(false);

        boton.setBorder(
                new EmptyBorder(10, 20, 10, 20)
        );

        boton.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        return boton;

    }

    // ==========================================
    // CREAR ETIQUETA
    // ==========================================

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        etiqueta.setForeground(TEXTO);

        etiqueta.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        return etiqueta;

    }
    
    

}
