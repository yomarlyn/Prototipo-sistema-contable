
package prototipo.sistema.contable.interfaces;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import prototipo.sistema.contable.datos.ArchivoCatalogoCuentas;
import prototipo.sistema.contable.modelo.CuentaContable;
import java.util.List;
import java.io.IOException;
import java.util.ArrayList;
import prototipo.sistema.contable.datos.ArchivoTransacciones;
import prototipo.sistema.contable.modelo.CabeceraTransaccion;
import prototipo.sistema.contable.modelo.DetalleTransaccion;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.toedter.calendar.JDateChooser;


public class FrmConsultas extends JPanel {

    // Colores utilizados en el sistema
    private final Color FONDO = new Color(245, 241, 235);
    private final Color MORADO = new Color(90, 48, 73);
    private final Color MORADO_OSCURO = new Color(47, 25, 38);
    private final Color MORADO_HOVER = new Color(115, 65, 95);
    private final Color BLANCO = Color.WHITE;
    private final Color TEXTO = new Color(56, 36, 50);
    private final Color BORDE = new Color(221, 198, 207);

    // Organización de los paneles
    private CardLayout cardLayout;
    private JPanel pnlConsultas;

    // Botones de navegación
    private JButton btnCatalogo;
    private JButton btnTransacciones;
    private JButton btnBalanzaGeneral;
    private JButton btnBalanzaComprobacion;
    private JButton btnResumenGastos;
    private JButton btnEstadoGanancias;

    public FrmConsultas() {

        configurarPanel();
        crearNavegacion();
        crearPanelesConsultas();
    }

    private void configurarPanel() {

        setLayout(new BorderLayout(0, 15));
        setBackground(FONDO);

        setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );
    }


    // NAVEGACIÓN ENTRE CONSULTAS
    private void crearNavegacion() {

        JPanel pnlNavegacion = new JPanel(
            new GridLayout(2, 3, 10, 10)
        );

        pnlNavegacion.setBackground(FONDO);

        btnCatalogo = crearBoton("Catálogo de cuentas");
        btnTransacciones = crearBoton("Transacciones");
        btnBalanzaGeneral = crearBoton("Balanza general");
        btnBalanzaComprobacion = crearBoton(
            "Balanza de comprobación"
        );
        btnResumenGastos = crearBoton("Resumen de gastos");
        btnEstadoGanancias = crearBoton(
            "Estado de ganancias y pérdidas"
        );

        pnlNavegacion.add(btnCatalogo);
        pnlNavegacion.add(btnTransacciones);
        pnlNavegacion.add(btnBalanzaGeneral);
        pnlNavegacion.add(btnBalanzaComprobacion);
        pnlNavegacion.add(btnResumenGastos);
        pnlNavegacion.add(btnEstadoGanancias);

        JPanel pnlSuperior = new JPanel(
            new BorderLayout(0, 20)
        );

        pnlSuperior.setBackground(FONDO);

        pnlSuperior.add(
            crearPanelEncabezadoReferencia(),
            BorderLayout.NORTH
        );

        pnlSuperior.add(
            pnlNavegacion,
            BorderLayout.CENTER
        );

        add(pnlSuperior, BorderLayout.NORTH);

        // Eventos de navegación
        btnCatalogo.addActionListener(e ->
            mostrarConsulta("catalogo", btnCatalogo)
        );

        btnTransacciones.addActionListener(e ->
            mostrarConsulta("transacciones", btnTransacciones)
        );

        btnBalanzaGeneral.addActionListener(e ->
            mostrarConsulta("balanzaGeneral", btnBalanzaGeneral)
        );

        btnBalanzaComprobacion.addActionListener(e ->
            mostrarConsulta("balanzaComprobacion",
                    btnBalanzaComprobacion)
        );

        btnResumenGastos.addActionListener(e ->
            mostrarConsulta("gastos", btnResumenGastos)
        );

        btnEstadoGanancias.addActionListener(e ->
            mostrarConsulta("ganancias", btnEstadoGanancias)
        );
    }

    // ENCABEZADO SUPERIOR
    private JPanel crearPanelEncabezadoReferencia() {

        JPanel panel = new JPanel(
            new BorderLayout(0, 5)
        );

        panel.setBackground(FONDO);

        JLabel titulo = new JLabel("Consultas");

        titulo.setFont(
            new Font("SansSerif", Font.BOLD, 27)
        );

        titulo.setForeground(MORADO);

        JLabel descripcion = new JLabel(
            "Consulta y revisa la información financiera del sistema."
        );

        descripcion.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        descripcion.setForeground(new Color(99, 99, 99));

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(descripcion, BorderLayout.CENTER);

        return panel;
    }

    // CREACIÓN DE BOTONES
    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        boton.setForeground(BLANCO);
        boton.setBackground(MORADO);

        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);

        boton.setPreferredSize(
            new Dimension(180, 43)
        );

        boton.setMargin(
            new Insets(8, 8, 8, 8)
        );

        boton.addMouseListener(
            new java.awt.event.MouseAdapter() {

                @Override
                public void mouseEntered(
                        java.awt.event.MouseEvent e) {

                    if (boton.getBackground() != MORADO_OSCURO) {
                        boton.setBackground(MORADO_HOVER);
                    }
                }

                @Override
                public void mouseExited(
                        java.awt.event.MouseEvent e) {

                    if (boton.getBackground() != MORADO_OSCURO) {
                        boton.setBackground(MORADO);
                    }
                }
            }
        );

        return boton;
    }

    // PANELES DE LAS CONSULTAS
    

private void crearPanelesConsultas() {

    // Inicializar el administrador de tarjetas.
    cardLayout = new CardLayout();

    // Crear el panel que contendrá las seis consultas.
    pnlConsultas = new JPanel(cardLayout);
    pnlConsultas.setBackground(FONDO);

    // Agregar las consultas con sus identificadores.
    pnlConsultas.add(
        crearPanelCatalogoCuentas(),
        "catalogo"
    );

    pnlConsultas.add(
        crearPanelTransacciones(),
        "transacciones"
    );

    pnlConsultas.add(
        crearPanelBalanzaGeneral(),
        "balanzaGeneral"
    );

    pnlConsultas.add(
        crearPanelBalanzaComprobacion(),
        "balanzaComprobacion"
    );

    pnlConsultas.add(
        crearPanelResumenGastos(),
        "gastos"
    );

    pnlConsultas.add(
        crearPanelEstadoGanancias(),
        "ganancias"
    );

    // Mostrar inicialmente la consulta del catálogo.
    cardLayout.show(pnlConsultas, "catalogo");

    // Agregar el contenedor al formulario.
    add(pnlConsultas, BorderLayout.CENTER);
}



private JPanel crearPanelCatalogoCuentas() {

    JPanel panel = new JPanel(new BorderLayout(10, 15));
    panel.setBackground(FONDO);
    panel.setBorder(
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    );

    // Título
    JLabel lblTitulo = new JLabel("Catálogo de cuentas");
    lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
    lblTitulo.setForeground(MORADO);

    JLabel lblDescripcion = new JLabel(
        "Consulta las cuentas registradas en el sistema."
    );
    lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDescripcion.setForeground(TEXTO);

    JPanel pnlTitulo = new JPanel();
    pnlTitulo.setLayout(new BoxLayout(pnlTitulo, BoxLayout.Y_AXIS));
    pnlTitulo.setBackground(FONDO);
    pnlTitulo.add(lblTitulo);
    pnlTitulo.add(Box.createVerticalStrut(5));
    pnlTitulo.add(lblDescripcion);

    // Filtros
    JPanel pnlFiltros = new JPanel(new GridBagLayout());
    pnlFiltros.setBackground(BLANCO);
    pnlFiltros.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        )
    );

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 8, 5, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel lblNumero = new JLabel("Número de cuenta:");
    JTextField txtNumero = new JTextField(15);

    JLabel lblDescripcionCuenta = new JLabel("Descripción:");
    JTextField txtDescripcion = new JTextField(15);

    JLabel lblTipo = new JLabel("Tipo de cuenta:");
    JComboBox<String> cmbTipo = new JComboBox<>(
        new String[]{
            "Todos",
            "Activos",
            "Pasivos",
            "Capital",
            "Ingresos",
            "Costos",
            "Gastos"
        }
    );

    JLabel lblEstado = new JLabel("Estado:");
    JComboBox<String> cmbEstado = new JComboBox<>(
        new String[]{
            "Todos",
            "Activo",
            "Inactivo"
        }
    );

    gbc.gridx = 0;
    gbc.gridy = 0;
    pnlFiltros.add(lblNumero, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(txtNumero, gbc);

    gbc.gridx = 2;
    pnlFiltros.add(lblDescripcionCuenta, gbc);

    gbc.gridx = 3;
    pnlFiltros.add(txtDescripcion, gbc);

    gbc.gridx = 0;
    gbc.gridy = 1;
    pnlFiltros.add(lblTipo, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(cmbTipo, gbc);

    gbc.gridx = 2;
    pnlFiltros.add(lblEstado, gbc);

    gbc.gridx = 3;
    pnlFiltros.add(cmbEstado, gbc);

    // Tabla
    String[] columnas = {
        "Número de cuenta",
        "Descripción",
        "Tipo",
        "Nivel",
        "Cuenta padre",
        "Grupo",
        "Débito acumulado",
        "Crédito acumulado",
        "Balance",
        "Estado"
    };

    DefaultTableModel modelo = new DefaultTableModel(
        columnas, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    JTable tabla = new JTable(modelo);
    tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    tabla.setRowHeight(28);
    tabla.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );
    tabla.getTableHeader().setBackground(MORADO);
    tabla.getTableHeader().setForeground(BLANCO);
    tabla.setSelectionBackground(
        new Color(230, 215, 225)
    );
    tabla.setSelectionForeground(TEXTO);

    JScrollPane scroll = new JScrollPane(tabla);
    scroll.setBorder(
        BorderFactory.createLineBorder(BORDE)
    );

    // Botones
    JButton btnConsultar = new JButton("Consultar");
    JButton btnLimpiar = new JButton("Limpiar");
    JButton btnImprimir = new JButton("Imprimir");

    estilizarBoton(btnConsultar);
    estilizarBoton(btnLimpiar);
    estilizarBoton(btnImprimir);
    
    btnImprimir.addActionListener(e -> {

        ImpresionReportes.imprimirCatalogoCuentas(tabla);

    });
    
// Crear el objeto encargado de acceder al catálogo.
ArchivoCatalogoCuentas archivo = new ArchivoCatalogoCuentas();

// Acción del botón Consultar.
btnConsultar.addActionListener(e -> {

    // Limpiar los registros anteriores.
    modelo.setRowCount(0);

    try {

        // Recuperar las cuentas almacenadas.
        ArrayList<CuentaContable> cuentas =
                archivo.cargarCuentas();

        // Obtener los valores de los filtros.
        String numero = txtNumero.getText().trim();
        String descripcion = txtDescripcion.getText()
                .trim().toLowerCase();

        String tipo = cmbTipo.getSelectedItem().toString();
        String estado = cmbEstado.getSelectedItem().toString();

        // Recorrer las cuentas recuperadas.
        for (CuentaContable cuenta : cuentas) {
            
            // Filtro por número de cuenta.
            boolean coincideNumero =
                    String.valueOf(cuenta.getNumeroCuenta())
                    .contains(numero);

            // Filtro por descripción.
            boolean coincideDescripcion =
                descripcion.isEmpty()
                || (cuenta.getDescripcion() != null
                && cuenta.getDescripcion()
                        .toLowerCase()
                        .contains(descripcion));

            // Filtro por grupo de cuenta.
            String grupoCuenta = cuenta.getGrupoCuenta() == null
                    ? ""
                    : cuenta.getGrupoCuenta().trim();

            boolean coincideTipo =
                    tipo.equalsIgnoreCase("Todos")
                    || normalizarTipo(grupoCuenta)
                            .equals(normalizarTipo(tipo));

            // Filtro por estado.
            String estadoCuenta = cuenta.getEstado() == null
                    ? ""
                    : cuenta.getEstado().trim();

            boolean coincideEstado =
                    estado.equalsIgnoreCase("Todos")
                    || estadoCuenta.equalsIgnoreCase(estado);

            // Agregar solamente las cuentas que coincidan.
            if (coincideNumero
                    && coincideDescripcion
                    && coincideTipo
                    && coincideEstado) {

                modelo.addRow(new Object[]{
                    cuenta.getNumeroCuenta(),
                    cuenta.getDescripcion(),
                    cuenta.getTipoCuenta(),
                    cuenta.getNivelCuenta(),
                    cuenta.getCuentaPadre(),
                    cuenta.getGrupoCuenta(),
                    String.format("%.2f",
                            cuenta.getDebitoAcumulado()),
                    String.format("%.2f",
                            cuenta.getCreditoAcumulado()),
                    String.format("%.2f",
                            cuenta.getBalance()),
                    cuenta.getEstado()
                });
            }
        }

        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    panel,
                    "No se encontraron cuentas con los criterios indicados.",
                    "Resultado de consulta",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

    } catch (IOException ex) {

        JOptionPane.showMessageDialog(
                panel,
                "Error al cargar el catálogo de cuentas:\n"
                + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
});

// Acción del botón Limpiar.
btnLimpiar.addActionListener(e -> {

    txtNumero.setText("");
    txtDescripcion.setText("");

    cmbTipo.setSelectedIndex(0);
    cmbEstado.setSelectedIndex(0);

    btnConsultar.doClick();
});

// Cargar todas las cuentas al abrir la consulta.
btnConsultar.doClick();

// Búsqueda automática al escribir en los campos.
javax.swing.event.DocumentListener listenerBusqueda =
        new javax.swing.event.DocumentListener() {

    @Override
    public void insertUpdate(
            javax.swing.event.DocumentEvent e) {
        btnConsultar.doClick();
    }

    @Override
    public void removeUpdate(
            javax.swing.event.DocumentEvent e) {
        btnConsultar.doClick();
    }

    @Override
    public void changedUpdate(
            javax.swing.event.DocumentEvent e) {
        btnConsultar.doClick();
    }
};

// Detectar cambios en los campos de texto.
txtNumero.getDocument().addDocumentListener(listenerBusqueda);
txtDescripcion.getDocument().addDocumentListener(listenerBusqueda);

// Detectar cambios en los selectores.
cmbTipo.addActionListener(e -> btnConsultar.doClick());
cmbEstado.addActionListener(e -> btnConsultar.doClick());


    JPanel pnlBotones = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 5)
    );
    pnlBotones.setBackground(FONDO);

    pnlBotones.add(btnConsultar);
    pnlBotones.add(btnLimpiar);
    pnlBotones.add(btnImprimir);
    

    // Organización
    JPanel pnlSuperior = new JPanel(new BorderLayout(10, 12));
    pnlSuperior.setBackground(FONDO);

    pnlSuperior.add(pnlTitulo, BorderLayout.NORTH);
    pnlSuperior.add(pnlFiltros, BorderLayout.CENTER);
    pnlSuperior.add(pnlBotones, BorderLayout.SOUTH);

    panel.add(pnlSuperior, BorderLayout.NORTH);
    panel.add(scroll, BorderLayout.CENTER);

    return panel;
}

private String normalizarTipo(String tipo) {

    if (tipo == null) {
        return "";
    }

    String resultado = tipo.trim().toUpperCase();

    if (resultado.endsWith("S")) {
        resultado = resultado.substring(
                0, resultado.length() - 1
        );
    }

    return resultado;
}




private JPanel crearPanelTransacciones() {

    JPanel panel = new JPanel(new BorderLayout(10, 15));
    panel.setBackground(FONDO);
    panel.setBorder(
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    );

    // =================================================
    // TÍTULO
    // =================================================

    JLabel lblTitulo = new JLabel("Consulta de transacciones");
    lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
    lblTitulo.setForeground(MORADO);

    JLabel lblDescripcion = new JLabel(
        "Consulta los movimientos contables utilizando los filtros disponibles."
    );
    lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDescripcion.setForeground(TEXTO);

    JPanel pnlTitulo = new JPanel();
    pnlTitulo.setLayout(new BoxLayout(pnlTitulo, BoxLayout.Y_AXIS));
    pnlTitulo.setBackground(FONDO);

    pnlTitulo.add(lblTitulo);
    pnlTitulo.add(Box.createVerticalStrut(5));
    pnlTitulo.add(lblDescripcion);

    // =================================================
    // PANEL DE FILTROS
    // =================================================

    JPanel pnlFiltros = new JPanel(new GridBagLayout());
    pnlFiltros.setBackground(BLANCO);
    pnlFiltros.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        )
    );

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(6, 8, 6, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Componentes de filtros

    JLabel lblFecha = new JLabel("Fecha específica:");
    JDateChooser txtFecha = crearSelectorFecha();

    JLabel lblFechaDesde = new JLabel("Desde:");
    JDateChooser txtFechaDesde = crearSelectorFecha();

    JLabel lblFechaHasta = new JLabel("Hasta:");
    JDateChooser txtFechaHasta = crearSelectorFecha();

    JLabel lblDocumento = new JLabel("Número de documento:");
    JTextField txtDocumento = new JTextField(12);

    JLabel lblTipoDocumento = new JLabel("Tipo de documento:");

    JComboBox<String> cmbTipoDocumento = new JComboBox<>(
        new String[]{
            "Todos",
            "Factura de compra",
            "Factura de venta",
            "Recibo de ingreso",
            "Comprobante de egreso",
            "Comprobante de diario",
            "Nota de crédito",
            "Nota de débito",
            "Orden de compra",
            "Orden de pago",
            "Recibo de caja",
            "Recibo de banco",
            "Depósito bancario",
            "Retiro bancario",
            "Transferencia bancaria",
            "Pago a proveedores",
            "Cobro a clientes",
            "Ajuste contable",
            "Asiento de apertura",
            "Asiento de cierre"
        }
    );

    // Primera fila

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 1;
    pnlFiltros.add(lblFecha, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(txtFecha, gbc);

    gbc.gridx = 2;
    pnlFiltros.add(lblDocumento, gbc);

    gbc.gridx = 3;
    pnlFiltros.add(txtDocumento, gbc);

    // Segunda fila

    gbc.gridx = 0;
    gbc.gridy = 1;
    pnlFiltros.add(lblFechaDesde, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(txtFechaDesde, gbc);

    gbc.gridx = 2;
    pnlFiltros.add(lblFechaHasta, gbc);

    gbc.gridx = 3;
    pnlFiltros.add(txtFechaHasta, gbc);

    // Tercera fila

    gbc.gridx = 0;
    gbc.gridy = 2;
    pnlFiltros.add(lblTipoDocumento, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(cmbTipoDocumento, gbc);

    // =================================================
    // TABLA DE TRANSACCIONES
    // =================================================

    String[] columnas = {
        "N.º Documento",
        "Tipo de documento",
        "Fecha",
        "Hora",
        "Descripción",
        "Cuenta",
        "Débito",
        "Crédito",
        "Estado"
    };

    DefaultTableModel modelo = new DefaultTableModel(
        columnas, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    JTable tabla = new JTable(modelo);

    tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    tabla.setRowHeight(28);

    tabla.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );

    tabla.getTableHeader().setBackground(MORADO);
    tabla.getTableHeader().setForeground(BLANCO);

    tabla.setSelectionBackground(new Color(230, 215, 225));
    tabla.setSelectionForeground(TEXTO);

    tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

    // Scroll interno de la tabla

    JScrollPane scroll = new JScrollPane(tabla);

    scroll.setBorder(
        BorderFactory.createLineBorder(BORDE)
    );

    scroll.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
    );

    scroll.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );

    // Espacio suficiente para visualizar la tabla

    scroll.setPreferredSize(new Dimension(900, 350));

    // =================================================
    // BOTONES
    // =================================================

    JButton btnConsultar = new JButton("Consultar");
    JButton btnLimpiar = new JButton("Limpiar");
    JButton btnImprimir = new JButton("Imprimir");

    estilizarBoton(btnConsultar);
    estilizarBoton(btnLimpiar);
    estilizarBoton(btnImprimir);

    // =================================================
    // PANEL DE BOTONES
    // =================================================

    JPanel pnlBotones = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 5)
    );

    pnlBotones.setBackground(FONDO);

    pnlBotones.add(btnConsultar);
    pnlBotones.add(btnLimpiar);
    pnlBotones.add(btnImprimir);

    // =================================================
    // ORGANIZACIÓN DE LA PANTALLA
    // =================================================

    JPanel pnlSuperior = new JPanel(
        new BorderLayout(10, 12)
    );

    pnlSuperior.setBackground(FONDO);

    pnlSuperior.add(pnlTitulo, BorderLayout.NORTH);
    pnlSuperior.add(pnlFiltros, BorderLayout.CENTER);
    pnlSuperior.add(pnlBotones, BorderLayout.SOUTH);

    panel.add(pnlSuperior, BorderLayout.NORTH);
    panel.add(scroll, BorderLayout.CENTER);

    // =================================================
    // CONEXIÓN CON LOS ARCHIVOS DE TRANSACCIONES
    // =================================================

    ArchivoTransacciones archivo = new ArchivoTransacciones();

    // =================================================
    // BOTÓN CONSULTAR
    // =================================================

    btnConsultar.addActionListener(e -> {

        modelo.setRowCount(0);

        SimpleDateFormat formato =
            new SimpleDateFormat("dd/MM/yyyy");

        formato.setLenient(false);

        try {

            // Obtener los filtros

            Date fechaEspecifica =
                normalizarFecha(txtFecha.getDate());

            Date fechaDesde =
                normalizarFecha(txtFechaDesde.getDate());

            Date fechaHasta =
                normalizarFecha(txtFechaHasta.getDate());

            String documento =
                txtDocumento.getText().trim();

            String tipo =
                cmbTipoDocumento.getSelectedItem().toString();

            // Validar rango de fechas

            if (fechaDesde != null
                    && fechaHasta != null
                    && fechaDesde.after(fechaHasta)) {

                JOptionPane.showMessageDialog(
                    panel,
                    "La fecha inicial no puede ser mayor que la fecha final.",
                    "Rango de fechas inválido",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // Cargar información de los archivos

            List<CabeceraTransaccion> cabeceras =
                archivo.cargarCabeceras();

            List<DetalleTransaccion> detalles =
                archivo.cargarDetalles();

            // Recorrer las cabeceras

            for (CabeceraTransaccion cabecera : cabeceras) {

                String numeroDocumento =
                    cabecera.getNumeroDocumento();

                // Filtro por documento

                boolean coincideDocumento =
                    documento.isEmpty()
                    || numeroDocumento.toLowerCase().contains(
                        documento.toLowerCase()
                    );

                // Filtro por tipo de documento

                boolean coincideTipo =
                    tipo.equalsIgnoreCase("Todos")
                    || normalizarTipoDocumento(tipo).equals(
                        normalizarTipoDocumento(
                            cabecera.getTipoDocumento()
                        )
                    );

                // Convertir fecha del documento

                Date fechaDocumento = normalizarFecha(
                    formato.parse(cabecera.getFecha())
                );

                // Filtro por fecha específica

                boolean coincideFecha =
                    fechaEspecifica == null
                    || fechaDocumento.equals(fechaEspecifica);

                // Filtro por fecha inicial

                boolean coincideDesde =
                    fechaDesde == null
                    || !fechaDocumento.before(fechaDesde);

                // Filtro por fecha final

                boolean coincideHasta =
                    fechaHasta == null
                    || !fechaDocumento.after(fechaHasta);

                // Verificar si cumple todos los filtros

                if (coincideDocumento
                        && coincideTipo
                        && coincideFecha
                        && coincideDesde
                        && coincideHasta) {

                    // Determinar el estado

                    String estado = cabecera.isEstatus()
                        ? "Procesada"
                        : "Pendiente";

                    boolean tieneDetalles = false;

                    // Buscar los movimientos del documento

                    for (DetalleTransaccion detalle : detalles) {

                        if (detalle.getNumeroDocumento()
                                .trim()
                                .equalsIgnoreCase(numeroDocumento.trim())) {

                            tieneDetalles = true;

                            modelo.addRow(new Object[]{

                                cabecera.getNumeroDocumento(),
                                cabecera.getTipoDocumento(),
                                cabecera.getFecha(),
                                cabecera.getHora(),
                                cabecera.getDescripcion(),
                                detalle.getNumeroCuenta(),

                                String.format(
                                    java.util.Locale.US,
                                    "%.2f",
                                    detalle.getDebito()
                                ),

                                String.format(
                                    java.util.Locale.US,
                                    "%.2f",
                                    detalle.getCredito()
                                ),

                                estado
                            });
                        }
                    }

                    // Mostrar cabecera aunque no tenga detalles

                    if (!tieneDetalles) {

                        modelo.addRow(new Object[]{
                            cabecera.getNumeroDocumento(),
                            cabecera.getTipoDocumento(),
                            cabecera.getFecha(),
                            cabecera.getHora(),
                            cabecera.getDescripcion(),
                            "Sin movimientos",
                            "0.00",
                            "0.00",
                            estado
                        });
                    }
                }
            }

            // Informar si no existen resultados

            if (modelo.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                    panel,
                    "No se encontraron transacciones con los filtros indicados.",
                    "Resultado de consulta",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (ParseException ex) {

            JOptionPane.showMessageDialog(
                panel,
                "Una de las fechas no es válida.\n"
                + "Utiliza el formato dd/MM/yyyy.",
                "Fecha incorrecta",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                panel,
                "No se pudieron cargar las transacciones:\n"
                + ex.getMessage(),
                "Error de consulta",
                JOptionPane.ERROR_MESSAGE
            );
        }
    });

    // =================================================
    // BOTÓN LIMPIAR
    // =================================================

    btnLimpiar.addActionListener(e -> {

        txtFecha.setDate(null);
        txtFechaDesde.setDate(null);
        txtFechaHasta.setDate(null);
        txtDocumento.setText("");

        cmbTipoDocumento.setSelectedIndex(0);

        btnConsultar.doClick();
    });

    // =================================================
    // IMPRESIÓN DEL REPORTE DE TRANSACCIONES
    // =================================================

    btnImprimir.addActionListener(e -> {

        StringBuilder criterios = new StringBuilder();

        // Fecha específica

        if (txtFecha.getDate() != null) {

            criterios.append("Fecha: ")
                .append(
                    new SimpleDateFormat("dd/MM/yyyy")
                        .format(txtFecha.getDate())
                )
                .append(" | ");
        }

        // Rango de fechas

        if (txtFechaDesde.getDate() != null
                || txtFechaHasta.getDate() != null) {

            SimpleDateFormat formatoFecha =
                new SimpleDateFormat("dd/MM/yyyy");

            criterios.append("Desde: ")
                .append(
                    txtFechaDesde.getDate() == null
                        ? "No especificada"
                        : formatoFecha.format(txtFechaDesde.getDate())
                )
                .append(" | Hasta: ")
                .append(
                    txtFechaHasta.getDate() == null
                        ? "No especificada"
                        : formatoFecha.format(txtFechaHasta.getDate())
                )
                .append(" | ");
        }

        // Número de documento

        if (!txtDocumento.getText().trim().isEmpty()) {

            criterios.append("Documento: ")
                .append(txtDocumento.getText().trim())
                .append(" | ");
        }

        // Tipo de documento

        if (cmbTipoDocumento.getSelectedIndex() != 0) {

            criterios.append("Tipo: ")
                .append(cmbTipoDocumento.getSelectedItem())
                .append(" | ");
        }

        if (criterios.length() == 0) {
            criterios.append("Todos los registros");
        }

        // Imprimir

        ImpresionReportes.imprimirTabla(
            tabla,
            "REPORTE DE TRANSACCIONES",
            criterios.toString(),
            "Movimientos encontrados: " + tabla.getRowCount()
        );
    });

    // =================================================
    // CARGAR TODAS LAS TRANSACCIONES AL ABRIR
    // =================================================

    btnConsultar.doClick();

    // =================================================
    // SCROLL GENERAL DE TODA LA PANTALLA
    // =================================================

    JScrollPane scrollGeneral = new JScrollPane(panel);

    scrollGeneral.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );

    scrollGeneral.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
    );

    scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);

    scrollGeneral.setBorder(null);

    JPanel panelConScroll = new JPanel(new BorderLayout());
    panelConScroll.setBackground(FONDO);

    panelConScroll.add(
        scrollGeneral,
        BorderLayout.CENTER
    );

    return panelConScroll;
}




private JPanel crearPanelBalanzaGeneral() {

    JPanel panel = new JPanel(new BorderLayout(10, 15));
    panel.setBackground(FONDO);
    panel.setBorder(
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    );

    // =================================================
    // TITULO
    // =================================================

    JLabel lblTitulo = new JLabel("Balance General");
    lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
    lblTitulo.setForeground(MORADO);

    JLabel lblDescripcion = new JLabel(
        "Estado de la situación financiera de la empresa a una fecha determinada."
    );
    lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDescripcion.setForeground(TEXTO);

    JPanel pnlTitulo = new JPanel();
    pnlTitulo.setLayout(new BoxLayout(pnlTitulo, BoxLayout.Y_AXIS));
    pnlTitulo.setBackground(FONDO);

    pnlTitulo.add(lblTitulo);
    pnlTitulo.add(Box.createVerticalStrut(5));
    pnlTitulo.add(lblDescripcion);

    // =================================================
    // FILTRO DE FECHA
    // =================================================

    JPanel pnlFiltros = new JPanel(new GridBagLayout());
    pnlFiltros.setBackground(BLANCO);
    pnlFiltros.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        )
    );

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(6, 8, 6, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel lblFecha = new JLabel("Fecha de corte:");
    JDateChooser txtFecha = crearSelectorFecha();

    gbc.gridx = 0;
    gbc.gridy = 0;
    pnlFiltros.add(lblFecha, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(txtFecha, gbc);

    // =================================================
    // TABLA DEL BALANCE GENERAL
    // =================================================

    String[] columnas = {
        "Sección",
        "Número de cuenta",
        "Descripción",
        "Balance"
    };

    DefaultTableModel modelo = new DefaultTableModel(
        columnas, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    JTable tabla = new JTable(modelo);

    tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    tabla.setRowHeight(28);

    tabla.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );

    tabla.getTableHeader().setBackground(MORADO);
    tabla.getTableHeader().setForeground(BLANCO);

    tabla.setSelectionBackground(new Color(230, 215, 225));
    tabla.setSelectionForeground(TEXTO);

    tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

    int[] anchos = {180, 150, 300, 160};

    for (int i = 0; i < anchos.length; i++) {
        tabla.getColumnModel()
             .getColumn(i)
             .setPreferredWidth(anchos[i]);
    }

    JScrollPane scroll = new JScrollPane(tabla);
    scroll.setBorder(BorderFactory.createLineBorder(BORDE));
    scroll.setPreferredSize(new Dimension(850, 350));

    // =================================================
    // ETIQUETA DE COMPROBACION
    // =================================================

    JLabel lblComprobacion = new JLabel(
        "Diferencia: RD$ 0.00"
    );

    lblComprobacion.setFont(
        new Font("Segoe UI", Font.BOLD, 15)
    );

    lblComprobacion.setForeground(MORADO);

    lblComprobacion.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        )
    );

    lblComprobacion.setBackground(BLANCO);
    lblComprobacion.setOpaque(true);

    // =================================================
    // BOTONES
    // =================================================

    JButton btnConsultar = new JButton("Consultar");
    JButton btnLimpiar = new JButton("Limpiar");
    JButton btnImprimir = new JButton("Imprimir");

    estilizarBoton(btnConsultar);
    estilizarBoton(btnLimpiar);
    estilizarBoton(btnImprimir);

    JPanel pnlBotones = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 5)
    );

    pnlBotones.setBackground(FONDO);

    pnlBotones.add(btnConsultar);
    pnlBotones.add(btnLimpiar);
    pnlBotones.add(btnImprimir);

    // =================================================
    // ORGANIZACION
    // =================================================

    JPanel pnlSuperior = new JPanel(
        new BorderLayout(10, 12)
    );

    pnlSuperior.setBackground(FONDO);
    pnlSuperior.add(pnlTitulo, BorderLayout.NORTH);
    pnlSuperior.add(pnlFiltros, BorderLayout.CENTER);
    pnlSuperior.add(pnlBotones, BorderLayout.SOUTH);

    JPanel pnlInferior = new JPanel(new BorderLayout());
    pnlInferior.setBackground(FONDO);
    pnlInferior.add(lblComprobacion, BorderLayout.CENTER);

    panel.add(pnlSuperior, BorderLayout.NORTH);
    panel.add(scroll, BorderLayout.CENTER);
    panel.add(pnlInferior, BorderLayout.SOUTH);

    // =================================================
    // BOTON CONSULTAR
    // =================================================

    btnConsultar.addActionListener(e -> {

        modelo.setRowCount(0);

        double totalActivos = 0;
        double totalPasivos = 0;
        double totalCapital = 0;

        double totalIngresos = 0;
        double totalCostos = 0;
        double totalGastos = 0;

        try {

            // Fecha de corte

            Date fechaCorte = normalizarFecha(
                txtFecha.getDate()
            );

            // Calcular los movimientos procesados
            // hasta la fecha seleccionada

            ConsultasContables.Resultado r =
                ConsultasContables.calcular(
                    null,
                    fechaCorte
                );

            // =================================================
            // RECORRER LAS CUENTAS DEL CATALOGO
            // =================================================

            for (CuentaContable cuenta : r.cuentas) {

                // Obtener numero de cuenta

                int numeroCuenta =
                    cuenta.getNumeroCuenta();

                // Obtener grupo contable de la cuenta

                int grupo = r.grupo(numeroCuenta);

                // Obtener movimientos acumulados

                ConsultasContables.Saldo saldo =
                    r.saldos.get(numeroCuenta);

                if (saldo == null) {
                    saldo = new ConsultasContables.Saldo();
                }

                // Solo mostrar cuentas de detalle.
                // Las generales ya contienen los movimientos
                // acumulados de sus cuentas hijas.

                if (!ConsultasContables.esDetalle(cuenta)) {
                    continue;
                }

                double balance =
                    ConsultasContables.balance(grupo, saldo);

                // =================================================
                // ACTIVOS
                // =================================================

                if (grupo == 1) {

                    totalActivos += balance;

                    modelo.addRow(new Object[]{
                        "Activo",
                        numeroCuenta,
                        cuenta.getDescripcion(),
                        ConsultasContables.dinero(balance)
                    });
                }

                // =================================================
                // PASIVOS
                // =================================================

                else if (grupo == 2) {

                    totalPasivos += balance;

                    modelo.addRow(new Object[]{
                        "Pasivo",
                        numeroCuenta,
                        cuenta.getDescripcion(),
                        ConsultasContables.dinero(balance)
                    });
                }

                // =================================================
                // CAPITAL
                // =================================================

                else if (grupo == 3) {

                    totalCapital += balance;

                    modelo.addRow(new Object[]{
                        "Capital",
                        numeroCuenta,
                        cuenta.getDescripcion(),
                        ConsultasContables.dinero(balance)
                    });
                }

                // =================================================
                // INGRESOS
                // =================================================

                else if (grupo == 4) {

                    totalIngresos += balance;
                }

                // =================================================
                // COSTOS
                // =================================================

                else if (grupo == 5) {

                    totalCostos += balance;
                }

                // =================================================
                // GASTOS
                // =================================================

                else if (grupo == 6) {

                    totalGastos += balance;
                }
            }

            // =================================================
            // TOTALES DE ACTIVOS, PASIVOS Y CAPITAL
            // =================================================

            modelo.addRow(new Object[]{
                "",
                "",
                "TOTAL ACTIVOS",
                ConsultasContables.dinero(totalActivos)
            });

            modelo.addRow(new Object[]{
                "",
                "",
                "TOTAL PASIVOS",
                ConsultasContables.dinero(totalPasivos)
            });

            modelo.addRow(new Object[]{
                "",
                "",
                "TOTAL CAPITAL",
                ConsultasContables.dinero(totalCapital)
            });

            // =================================================
            // RESULTADO DEL PERIODO
            // =================================================

            double resultadoPeriodo =
                totalIngresos - totalCostos - totalGastos;

            modelo.addRow(new Object[]{
                "Resultado",
                "",
                "Ingresos del período",
                ConsultasContables.dinero(totalIngresos)
            });

            modelo.addRow(new Object[]{
                "Resultado",
                "",
                "Costos del período",
                ConsultasContables.dinero(totalCostos)
            });

            modelo.addRow(new Object[]{
                "Resultado",
                "",
                "Gastos del período",
                ConsultasContables.dinero(totalGastos)
            });

            modelo.addRow(new Object[]{
                "Resultado",
                "",
                "Resultado neto del período",
                ConsultasContables.dinero(resultadoPeriodo)
            });

            // =================================================
            // TOTAL PASIVO Y PATRIMONIO
            // =================================================

            double totalPasivoCapital =
                totalPasivos + totalCapital + resultadoPeriodo;

            modelo.addRow(new Object[]{
                "",
                "",
                "TOTAL PASIVO Y PATRIMONIO",
                ConsultasContables.dinero(totalPasivoCapital)
            });

            // =================================================
            // COMPROBACION DEL BALANCE
            // =================================================

            double diferencia =
                totalActivos - totalPasivoCapital;

            lblComprobacion.setText(
                "Activos: "
                + ConsultasContables.dinero(totalActivos)
                + "     |     Pasivos y patrimonio: "
                + ConsultasContables.dinero(totalPasivoCapital)
                + "     |     Diferencia: "
                + ConsultasContables.dinero(diferencia)
            );

            if (Math.abs(diferencia) < 0.01) {

                lblComprobacion.setForeground(
                    new Color(35, 125, 75)
                );

            } else {

                lblComprobacion.setForeground(
                    new Color(180, 55, 55)
                );
            }

            // =================================================
            // VALIDAR SI HAY INFORMACION
            // =================================================

            if (r.cuentas.isEmpty()) {

                JOptionPane.showMessageDialog(
                    panel,
                    "No existen cuentas para generar el balance general.",
                    "Sin información",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

            // Informar si el balance no cuadra

            else if (Math.abs(diferencia) >= 0.01) {

                JOptionPane.showMessageDialog(
                    panel,
                    "El balance general presenta un descuadre de "
                    + ConsultasContables.dinero(diferencia)
                    + ".\nRevisa los movimientos y los saldos contables.",
                    "Balance descuadrado",
                    JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                panel,
                "No se pudo generar el balance general:\n"
                + ex.getMessage(),
                "Error de consulta",
                JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }
    });

    // =================================================
    // BOTON LIMPIAR
    // =================================================

    btnLimpiar.addActionListener(e -> {

        txtFecha.setDate(null);
        btnConsultar.doClick();
    });

    // =================================================
    // IMPRESION
    // =================================================

    btnImprimir.addActionListener(e -> {

        String criterio;

        if (txtFecha.getDate() != null) {

            criterio = "Fecha de corte: "
                + new SimpleDateFormat("dd/MM/yyyy")
                    .format(txtFecha.getDate());

        } else {

            criterio = "Fecha de corte: Todas las fechas";
        }

        ImpresionReportes.imprimirTabla(
            tabla,
            "BALANCE GENERAL",
            criterio,
            lblComprobacion.getText()
        );
    });

    // =================================================
    // CARGAR AL ABRIR
    // =================================================

    btnConsultar.doClick();

    // =================================================
    // SCROLL GENERAL
    // =================================================

    JScrollPane scrollGeneral = new JScrollPane(panel);

    scrollGeneral.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );

    scrollGeneral.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
    );

    scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);
    scrollGeneral.setBorder(null);

    JPanel panelConScroll = new JPanel(new BorderLayout());
    panelConScroll.setBackground(FONDO);

    panelConScroll.add(
        scrollGeneral,
        BorderLayout.CENTER
    );

    return panelConScroll;
}



private JPanel crearPanelBalanzaComprobacion() {

    JPanel panel = new JPanel(new BorderLayout(10, 15));
    panel.setBackground(FONDO);

    panel.setBorder(
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    );

    // =========================================
    // ENCABEZADO
    // =========================================

    JLabel lblTitulo = new JLabel("Balanza de comprobación");
    lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
    lblTitulo.setForeground(MORADO);

    JLabel lblDescripcion = new JLabel(
        "Verifica los movimientos y saldos de las cuentas contables."
    );

    lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDescripcion.setForeground(TEXTO);

    JPanel pnlTitulo = new JPanel();
    pnlTitulo.setLayout(new BoxLayout(pnlTitulo, BoxLayout.Y_AXIS));
    pnlTitulo.setBackground(FONDO);

    pnlTitulo.add(lblTitulo);
    pnlTitulo.add(Box.createVerticalStrut(5));
    pnlTitulo.add(lblDescripcion);

    // =========================================
    // FILTROS
    // =========================================

    JPanel pnlFiltros = new JPanel(new GridBagLayout());
    pnlFiltros.setBackground(BLANCO);

    pnlFiltros.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        )
    );

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(6, 8, 6, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel lblFechaDesde = new JLabel("Fecha inicial:");
    JDateChooser txtFechaDesde = crearSelectorFecha();

    JLabel lblFechaHasta = new JLabel("Fecha final:");
    JDateChooser txtFechaHasta = crearSelectorFecha();

    JLabel lblTipoCuenta = new JLabel("Tipo de cuenta:");

    JComboBox<String> cmbTipoCuenta = new JComboBox<>(
        new String[]{
            "Todos",
            "Activos",
            "Pasivos",
            "Capital",
            "Ingresos",
            "Costos",
            "Gastos"
        }
    );

    // Primera fila
    gbc.gridx = 0;
    gbc.gridy = 0;
    pnlFiltros.add(lblFechaDesde, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(txtFechaDesde, gbc);

    gbc.gridx = 2;
    pnlFiltros.add(lblFechaHasta, gbc);

    gbc.gridx = 3;
    pnlFiltros.add(txtFechaHasta, gbc);

    // Segunda fila
    gbc.gridx = 0;
    gbc.gridy = 1;
    pnlFiltros.add(lblTipoCuenta, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(cmbTipoCuenta, gbc);

    // =========================================
    // TABLA
    // =========================================

    String[] columnas = {
        "Número de cuenta",
        "Descripción",
        "Débito",
        "Crédito",
        "Saldo deudor",
        "Saldo acreedor"
    };

    DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    JTable tabla = new JTable(modelo);

    tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    tabla.setRowHeight(30);
    tabla.setShowVerticalLines(false);
    tabla.setGridColor(BORDE);

    tabla.setSelectionBackground(new Color(230, 215, 225));
    tabla.setSelectionForeground(TEXTO);

    tabla.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );

    tabla.getTableHeader().setBackground(MORADO);
    tabla.getTableHeader().setForeground(BLANCO);

    tabla.getTableHeader().setPreferredSize(
        new Dimension(0, 35)
    );

    JScrollPane scroll = new JScrollPane(tabla);
    scroll.setBorder(BorderFactory.createLineBorder(BORDE));
    scroll.getViewport().setBackground(BLANCO);

    // =========================================
    // RESUMEN DE TOTALES
    // =========================================

    JPanel pnlTotales = new JPanel(new GridLayout(2, 2, 10, 10));
    pnlTotales.setBackground(FONDO);

    JLabel lblTotalDebito = new JLabel(
        "<html><b>Total débito</b><br>RD$ 0.00</html>"
    );

    JLabel lblTotalCredito = new JLabel(
        "<html><b>Total crédito</b><br>RD$ 0.00</html>"
    );

    JLabel lblSaldoDeudor = new JLabel(
        "<html><b>Total saldo deudor</b><br>RD$ 0.00</html>"
    );

    JLabel lblSaldoAcreedor = new JLabel(
        "<html><b>Total saldo acreedor</b><br>RD$ 0.00</html>"
    );

    JLabel[] etiquetas = {
        lblTotalDebito,
        lblTotalCredito,
        lblSaldoDeudor,
        lblSaldoAcreedor
    };

    for (JLabel etiqueta : etiquetas) {

        etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiqueta.setForeground(MORADO);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(BLANCO);

        etiqueta.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
            )
        );

        pnlTotales.add(etiqueta);
    }

    // =========================================
    // BOTONES
    // =========================================

    JButton btnConsultar = new JButton("Consultar");
    JButton btnLimpiar = new JButton("Limpiar");
    JButton btnImprimir = new JButton("Imprimir");

    estilizarBoton(btnConsultar);
    estilizarBoton(btnLimpiar);
    estilizarBoton(btnImprimir);

    // =========================================
    // IMPRESIÓN
    // =========================================

    btnImprimir.addActionListener(e -> {

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat("dd/MM/yyyy");

        String fechaDesde = txtFechaDesde.getDate() == null
                ? "No especificada"
                : formatoFecha.format(txtFechaDesde.getDate());

        String fechaHasta = txtFechaHasta.getDate() == null
                ? "No especificada"
                : formatoFecha.format(txtFechaHasta.getDate());

        String tipo = cmbTipoCuenta.getSelectedItem().toString();

        String criterios =
                "Desde: " + fechaDesde
                + " | Hasta: " + fechaHasta
                + " | Tipo de cuenta: " + tipo;

        String resumen =
                "Débitos: " + obtenerTextoEtiqueta(lblTotalDebito)
                + " | Créditos: " + obtenerTextoEtiqueta(lblTotalCredito)
                + " | Saldo deudor: " + obtenerTextoEtiqueta(lblSaldoDeudor)
                + " | Saldo acreedor: " + obtenerTextoEtiqueta(lblSaldoAcreedor);

        ImpresionReportes.imprimirTabla(
                tabla,
                "BALANZA DE COMPROBACIÓN",
                criterios,
                resumen
        );
    });

    JPanel pnlBotones = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 5)
    );

    pnlBotones.setBackground(FONDO);

    pnlBotones.add(btnConsultar);
    pnlBotones.add(btnLimpiar);
    pnlBotones.add(btnImprimir);

    // =========================================
    // ORGANIZACIÓN
    // =========================================

    JPanel pnlSuperior = new JPanel(new BorderLayout(10, 15));
    pnlSuperior.setBackground(FONDO);

    pnlSuperior.add(pnlTitulo, BorderLayout.NORTH);
    pnlSuperior.add(pnlFiltros, BorderLayout.CENTER);
    pnlSuperior.add(pnlBotones, BorderLayout.SOUTH);

    JPanel pnlInferior = new JPanel(new BorderLayout(10, 10));
    pnlInferior.setBackground(FONDO);

    pnlInferior.add(pnlTotales, BorderLayout.NORTH);

    panel.add(pnlSuperior, BorderLayout.NORTH);
    panel.add(scroll, BorderLayout.CENTER);
    panel.add(pnlInferior, BorderLayout.SOUTH);

    // =========================================
    // LÓGICA DE CONSULTA
    // =========================================

    java.util.function.Consumer<Boolean> ejecutarConsulta = mostrarMensaje -> {

        modelo.setRowCount(0);

        try {

            Date ini = txtFechaDesde.getDate();
            Date fin = txtFechaHasta.getDate();

            if (ini != null && fin != null
                    && ConsultasContables.soloFecha(ini)
                            .after(ConsultasContables.soloFecha(fin))) {

                if (mostrarMensaje) {
                    JOptionPane.showMessageDialog(
                            panel,
                            "La fecha inicial no puede ser mayor que la fecha final.",
                            "Rango de fechas inválido",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

                return;
            }

            ConsultasContables.Resultado r =
                    ConsultasContables.calcular(ini, fin);

            String tipo = cmbTipoCuenta.getSelectedItem().toString();

            double totDeb = 0;
            double totCred = 0;
            double totDeudor = 0;
            double totAcreedor = 0;

            for (CuentaContable c : r.cuentas) {

                ConsultasContables.Saldo s =
                        r.saldos.get(c.getNumeroCuenta());

                if (s == null
                        || !ConsultasContables.esDetalle(c)
                        || !ConsultasContables.coincideTipo(
                                r.grupo(c.getNumeroCuenta()), tipo)) {
                    continue;
                }

                double dif = s.debito - s.credito;

                double deudor = dif > 0 ? dif : 0;
                double acreedor = dif < 0 ? -dif : 0;

                modelo.addRow(new Object[]{
                    c.getNumeroCuenta(),
                    c.getDescripcion(),
                    ConsultasContables.dinero(s.debito),
                    ConsultasContables.dinero(s.credito),
                    ConsultasContables.dinero(deudor),
                    ConsultasContables.dinero(acreedor)
                });

                totDeb += s.debito;
                totCred += s.credito;
                totDeudor += deudor;
                totAcreedor += acreedor;
            }

            // Fila de totales
            modelo.addRow(new Object[]{
                "",
                "TOTALES",
                ConsultasContables.dinero(totDeb),
                ConsultasContables.dinero(totCred),
                ConsultasContables.dinero(totDeudor),
                ConsultasContables.dinero(totAcreedor)
            });

            actualizarEtiquetaTotal(
                    lblTotalDebito, "Total débito", totDeb
            );

            actualizarEtiquetaTotal(
                    lblTotalCredito, "Total crédito", totCred
            );

            actualizarEtiquetaTotal(
                    lblSaldoDeudor, "Total saldo deudor", totDeudor
            );

            actualizarEtiquetaTotal(
                    lblSaldoAcreedor, "Total saldo acreedor", totAcreedor
            );

            // =========================================
            // MENSAJE DE COMPROBACIÓN
            // =========================================

            if (mostrarMensaje) {

                if (tipo.equals("Todos")) {

                    boolean cuadrada =
                            Math.abs(totDeb - totCred) < 0.01
                            && Math.abs(totDeudor - totAcreedor) < 0.01;

                    JOptionPane.showMessageDialog(
                            panel,
                            cuadrada
                                    ? "La balanza de comprobación está cuadrada."
                                    : "La balanza de comprobación presenta diferencias.",
                            "Resultado de la consulta",
                            cuadrada
                                    ? JOptionPane.INFORMATION_MESSAGE
                                    : JOptionPane.WARNING_MESSAGE
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            panel,
                            "Para comprobar si la balanza está cuadrada, "
                            + "debe consultar la balanza completa seleccionando "
                            + "\"Todos\" en el tipo de cuenta.",
                            "Comprobación incompleta",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    panel,
                    "No se pudo consultar la balanza de comprobación:\n"
                    + ex.getMessage(),
                    "Error de consulta",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    };

    // =========================================
    // EVENTOS
    // =========================================

    // Consulta manual
    btnConsultar.addActionListener(e ->
            ejecutarConsulta.accept(true)
    );

    // Limpiar sin mostrar mensajes
    btnLimpiar.addActionListener(e -> {
        txtFechaDesde.setDate(null);
        txtFechaHasta.setDate(null);
        cmbTipoCuenta.setSelectedIndex(0);
        ejecutarConsulta.accept(false);
    });

    // Cambios de fechas sin mostrar mensajes
    txtFechaDesde.addPropertyChangeListener(
            "date", e -> ejecutarConsulta.accept(false)
    );

    txtFechaHasta.addPropertyChangeListener(
            "date", e -> ejecutarConsulta.accept(false)
    );

    // Cambio de tipo sin mostrar mensajes
    cmbTipoCuenta.addActionListener(
            e -> ejecutarConsulta.accept(false)
    );

    // Al entrar al módulo, consultar sin mostrar mensajes
    panel.addComponentListener(new java.awt.event.ComponentAdapter() {
        @Override
        public void componentShown(java.awt.event.ComponentEvent e) {
            ejecutarConsulta.accept(false);
        }
    });

    // Consulta inicial sin mostrar mensajes
    ejecutarConsulta.accept(false);

    // =========================================
    // SCROLL GENERAL
    // =========================================

    JScrollPane scrollGeneral = new JScrollPane(panel);

    scrollGeneral.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );

    scrollGeneral.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
    );

    scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);
    scrollGeneral.setBorder(null);
    scrollGeneral.getViewport().setBackground(FONDO);

    JPanel contenedor = new JPanel(new BorderLayout());
    contenedor.setBackground(FONDO);
    contenedor.add(scrollGeneral, BorderLayout.CENTER);

    return contenedor;
}


private JPanel crearPanelResumenGastos() {

    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(FONDO);
    panel.setBorder(
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    );

    // =========================================
    // ENCABEZADO
    // =========================================

    JPanel pnlEncabezado = new JPanel();
    pnlEncabezado.setLayout(
        new BoxLayout(pnlEncabezado, BoxLayout.Y_AXIS)
    );
    pnlEncabezado.setBackground(FONDO);

    JLabel lblTitulo = new JLabel("Resumen de gastos generales");
    lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
    lblTitulo.setForeground(MORADO);

    JLabel lblDescripcion = new JLabel(
        "Consulta los gastos registrados durante un período determinado."
    );
    lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDescripcion.setForeground(TEXTO);

    pnlEncabezado.add(lblTitulo);
    pnlEncabezado.add(Box.createVerticalStrut(5));
    pnlEncabezado.add(lblDescripcion);

    // =========================================
    // PANEL DE FILTROS
    // =========================================

    JPanel pnlFiltros = new JPanel(new GridBagLayout());
    pnlFiltros.setBackground(BLANCO);
    pnlFiltros.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        )
    );

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 8, 5, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    JLabel lblFechaInicial = new JLabel("Fecha inicial:");
    JLabel lblFechaFinal = new JLabel("Fecha final:");
    JLabel lblCuenta = new JLabel("Cuenta de gastos:");

    JDateChooser txtFechaInicial = crearSelectorFecha();
    JDateChooser txtFechaFinal = crearSelectorFecha();

    JComboBox<String> cmbCuentaGastos = new JComboBox<>();

    cmbCuentaGastos.addItem("Todas las cuentas");

    Font fuenteFiltros = new Font("Segoe UI", Font.PLAIN, 13);

    lblFechaInicial.setFont(fuenteFiltros);
    lblFechaFinal.setFont(fuenteFiltros);
    lblCuenta.setFont(fuenteFiltros);

    txtFechaInicial.setFont(fuenteFiltros);
    txtFechaFinal.setFont(fuenteFiltros);
    cmbCuentaGastos.setFont(fuenteFiltros);

    gbc.gridx = 0;
    gbc.gridy = 0;
    pnlFiltros.add(lblFechaInicial, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(txtFechaInicial, gbc);

    gbc.gridx = 2;
    pnlFiltros.add(lblFechaFinal, gbc);

    gbc.gridx = 3;
    pnlFiltros.add(txtFechaFinal, gbc);

    gbc.gridx = 0;
    gbc.gridy = 1;
    pnlFiltros.add(lblCuenta, gbc);

    gbc.gridx = 1;
    gbc.gridwidth = 3;
    pnlFiltros.add(cmbCuentaGastos, gbc);
    gbc.gridwidth = 1;

    // =========================================
    // PANEL SUPERIOR
    // =========================================

    JPanel pnlSuperior = new JPanel(new BorderLayout(10, 15));
    pnlSuperior.setBackground(FONDO);

    pnlSuperior.add(pnlEncabezado, BorderLayout.NORTH);
    pnlSuperior.add(pnlFiltros, BorderLayout.CENTER);

    // =========================================
    // TABLA DE RESULTADOS
    // =========================================

    String[] columnas = {
        "Número de cuenta",
        "Descripción",
        "Cantidad de movimientos",
        "Débito acumulado",
        "Crédito acumulado",
        "Total de gastos"
    };

    DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    JTable tabla = new JTable(modelo);

    tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    tabla.setRowHeight(30);
    tabla.setForeground(TEXTO);
    tabla.setBackground(BLANCO);
    tabla.setGridColor(BORDE);
    tabla.setShowVerticalLines(false);
    tabla.setSelectionBackground(new Color(230, 216, 225));
    tabla.setSelectionForeground(TEXTO);

    tabla.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );
    tabla.getTableHeader().setBackground(MORADO);
    tabla.getTableHeader().setForeground(BLANCO);
    tabla.getTableHeader().setPreferredSize(
        new Dimension(0, 38)
    );
    tabla.getTableHeader().setReorderingAllowed(false);

    JScrollPane scrollTabla = new JScrollPane(tabla);
    scrollTabla.setBorder(BorderFactory.createLineBorder(BORDE));
    scrollTabla.getViewport().setBackground(BLANCO);

    // =========================================
    // RESUMEN DE GASTOS
    // =========================================

    JPanel pnlResumen = new JPanel(new BorderLayout());
    pnlResumen.setBackground(BLANCO);
    pnlResumen.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        )
    );

    JLabel lblTotal = new JLabel("TOTAL GENERAL DE GASTOS:");
    lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
    lblTotal.setForeground(MORADO);

    JLabel lblMontoTotal = new JLabel("RD$ 0.00");
    lblMontoTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
    lblMontoTotal.setForeground(MORADO);

    pnlResumen.add(lblTotal, BorderLayout.WEST);
    pnlResumen.add(lblMontoTotal, BorderLayout.EAST);

    // =========================================
    // BOTONES
    // =========================================

    JPanel pnlBotones = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 5)
    );
    pnlBotones.setBackground(FONDO);

    JButton btnConsultar = new JButton("Consultar");
    JButton btnLimpiar = new JButton("Limpiar");
    JButton btnImprimir = new JButton("Imprimir");

    estilizarBoton(btnConsultar);
    estilizarBoton(btnLimpiar);
    estilizarBoton(btnImprimir);

    // =========================================
    // IMPRESIÓN
    // =========================================

    btnImprimir.addActionListener(e -> {

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat("dd/MM/yyyy");

        String fechaInicial = txtFechaInicial.getDate() == null
                ? "No especificada"
                : formatoFecha.format(txtFechaInicial.getDate());

        String fechaFinal = txtFechaFinal.getDate() == null
                ? "No especificada"
                : formatoFecha.format(txtFechaFinal.getDate());

        String cuenta = cmbCuentaGastos.getSelectedItem() == null
                ? "Todas las cuentas"
                : cmbCuentaGastos.getSelectedItem().toString();

        String criterios =
                "Fecha inicial: " + fechaInicial
                + " | Fecha final: " + fechaFinal
                + " | Cuenta: " + cuenta;

        String resumen =
                "Total general de gastos: " + lblMontoTotal.getText()
                + " | Cuentas encontradas: " + modelo.getRowCount();

        ImpresionReportes.imprimirTabla(
                tabla,
                "RESUMEN DE GASTOS GENERALES",
                criterios,
                resumen
        );
    });

    pnlBotones.add(btnConsultar);
    pnlBotones.add(btnLimpiar);
    pnlBotones.add(btnImprimir);

    pnlSuperior.add(pnlBotones, BorderLayout.SOUTH);

    // =========================================
    // PANEL INFERIOR
    // =========================================

    JPanel pnlInferior = new JPanel(new BorderLayout(10, 10));
    pnlInferior.setBackground(FONDO);
    pnlInferior.add(pnlResumen, BorderLayout.CENTER);

    // =========================================
    // ORGANIZACIÓN GENERAL
    // =========================================

    panel.add(pnlSuperior, BorderLayout.NORTH);
    panel.add(scrollTabla, BorderLayout.CENTER);
    panel.add(pnlInferior, BorderLayout.SOUTH);

    // =========================================
    // CARGAR CUENTAS DE GASTOS EN EL COMBO
    // =========================================

    try {

        ConsultasContables.Resultado base =
                ConsultasContables.calcular(null, null);

        for (CuentaContable c : base.cuentas) {

            if (base.grupo(c.getNumeroCuenta()) == 6
                    && !ConsultasContables.esDetalle(c)
                    && c.getCuentaPadre() != 0) {

                cmbCuentaGastos.addItem(
                        c.getNumeroCuenta()
                        + " - "
                        + c.getDescripcion()
                );
            }
        }

    } catch (Exception ex) {

        JOptionPane.showMessageDialog(
                panel,
                "No se pudieron cargar las cuentas de gastos:\n"
                + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================================
    // CONTROL PARA EVITAR CONSULTAS REPETIDAS
    // AL LIMPIAR LOS FILTROS
    // =========================================

    final boolean[] limpiando = {false};

    // =========================================
    // LÓGICA DE CONSULTA
    // =========================================

    java.util.function.Consumer<Boolean> ejecutarConsulta = mostrarMensaje -> {

        modelo.setRowCount(0);
        lblMontoTotal.setText("RD$ 0.00");

        try {

            Date ini = txtFechaInicial.getDate();
            Date fin = txtFechaFinal.getDate();

            // Validar rango de fechas
            if (ini != null && fin != null
                    && ConsultasContables.soloFecha(ini)
                            .after(ConsultasContables.soloFecha(fin))) {

                if (mostrarMensaje) {
                    JOptionPane.showMessageDialog(
                            panel,
                            "La fecha inicial no puede ser mayor que la fecha final.",
                            "Rango de fechas inválido",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

                return;
            }

            ConsultasContables.Resultado r =
                    ConsultasContables.calcular(ini, fin);

            // Obtener cuenta seleccionada
            int filtro = 0;

            if (cmbCuentaGastos.getSelectedIndex() > 0) {

                filtro = Integer.parseInt(
                        cmbCuentaGastos.getSelectedItem()
                                .toString()
                                .split(" - ")[0]
                                .trim()
                );
            }

            double totalGeneral = 0;

            // Recorrer cuentas del catálogo
            for (CuentaContable c : r.cuentas) {

                int numero = c.getNumeroCuenta();

                ConsultasContables.Saldo s =
                        r.saldos.get(numero);

                // Solo cuentas de detalle del grupo Gastos
                if (s == null
                        || r.grupo(numero) != 6
                        || !ConsultasContables.esDetalle(c)) {
                    continue;
                }

                // Aplicar filtro de cuenta general seleccionada
                if (filtro != 0
                        && !r.esDescendiente(numero, filtro)) {
                    continue;
                }

                // Calcular gasto neto de la cuenta
                double totalCuenta = s.debito - s.credito;

                // No mostrar cuentas sin gasto neto
                if (Math.abs(totalCuenta) < 0.01) {
                    continue;
                }

                modelo.addRow(new Object[]{
                    numero,
                    c.getDescripcion(),
                    s.movimientos,
                    ConsultasContables.dinero(s.debito),
                    ConsultasContables.dinero(s.credito),
                    ConsultasContables.dinero(totalCuenta)
                });

                totalGeneral += totalCuenta;
            }

            // Actualizar total general
            lblMontoTotal.setText(
                    "RD$ " + ConsultasContables.dinero(totalGeneral)
            );

            // Avisar si no se encontraron cuentas
            if (mostrarMensaje && modelo.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                        panel,
                        "No se encontraron gastos para los criterios seleccionados.",
                        "Sin resultados",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {

            if (mostrarMensaje) {
                JOptionPane.showMessageDialog(
                        panel,
                        "No se pudo consultar el resumen de gastos:\n"
                        + ex.getMessage(),
                        "Error de consulta",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            ex.printStackTrace();
        }
    };

    // =========================================
    // EVENTOS
    // =========================================

    // Consulta manual
    btnConsultar.addActionListener(e ->
            ejecutarConsulta.accept(true)
    );

    // Limpiar filtros
    btnLimpiar.addActionListener(e -> {

        limpiando[0] = true;

        txtFechaInicial.setDate(null);
        txtFechaFinal.setDate(null);
        cmbCuentaGastos.setSelectedIndex(0);

        limpiando[0] = false;

        ejecutarConsulta.accept(false);
    });

    // Cambios de fechas sin mensajes
    txtFechaInicial.addPropertyChangeListener("date", e -> {

        if (!limpiando[0]) {
            ejecutarConsulta.accept(false);
        }
    });

    txtFechaFinal.addPropertyChangeListener("date", e -> {

        if (!limpiando[0]) {
            ejecutarConsulta.accept(false);
        }
    });

    // Cambio de cuenta sin mensajes
    cmbCuentaGastos.addActionListener(e -> {

        if (!limpiando[0]) {
            ejecutarConsulta.accept(false);
        }
    });

    // Al entrar al módulo, consultar sin mensajes
    panel.addComponentListener(
        new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(
                    java.awt.event.ComponentEvent e) {

                ejecutarConsulta.accept(false);
            }
        }
    );

    // Consulta inicial sin mensajes
    ejecutarConsulta.accept(false);

    // =========================================
    // SCROLL GENERAL
    // =========================================

    JScrollPane scrollGeneral = new JScrollPane(panel);

    scrollGeneral.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );

    scrollGeneral.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
    );

    scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);
    scrollGeneral.setBorder(null);
    scrollGeneral.getViewport().setBackground(FONDO);

    JPanel contenedor = new JPanel(new BorderLayout());
    contenedor.setBackground(FONDO);
    contenedor.add(scrollGeneral, BorderLayout.CENTER);

    return contenedor;
}


private JPanel crearPanelEstadoGanancias() {

    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(FONDO);
    panel.setBorder(
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    );

    // =========================================
    // ENCABEZADO
    // =========================================

    JPanel pnlEncabezado = new JPanel();
    pnlEncabezado.setLayout(
        new BoxLayout(pnlEncabezado, BoxLayout.Y_AXIS)
    );
    pnlEncabezado.setBackground(FONDO);

    JLabel lblTitulo = new JLabel("Estado de ganancias y pérdidas");
    lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
    lblTitulo.setForeground(MORADO);

    JLabel lblDescripcion = new JLabel(
        "Consulta los ingresos, costos y gastos para conocer el resultado del período."
    );
    lblDescripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDescripcion.setForeground(TEXTO);

    pnlEncabezado.add(lblTitulo);
    pnlEncabezado.add(Box.createVerticalStrut(5));
    pnlEncabezado.add(lblDescripcion);

    // =========================================
    // FILTROS
    // =========================================

    JPanel pnlFiltros = new JPanel(new GridBagLayout());
    pnlFiltros.setBackground(BLANCO);
    pnlFiltros.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        )
    );

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 8, 5, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;

    JLabel lblFechaInicial = new JLabel("Fecha inicial:");
    JLabel lblFechaFinal = new JLabel("Fecha final:");

    JDateChooser txtFechaInicial = crearSelectorFecha();
    JDateChooser txtFechaFinal = crearSelectorFecha();

    Font fuenteFiltros = new Font("Segoe UI", Font.PLAIN, 13);

    lblFechaInicial.setFont(fuenteFiltros);
    lblFechaFinal.setFont(fuenteFiltros);
    txtFechaInicial.setFont(fuenteFiltros);
    txtFechaFinal.setFont(fuenteFiltros);

    gbc.gridx = 0;
    gbc.gridy = 0;
    pnlFiltros.add(lblFechaInicial, gbc);

    gbc.gridx = 1;
    pnlFiltros.add(txtFechaInicial, gbc);

    gbc.gridx = 2;
    pnlFiltros.add(lblFechaFinal, gbc);

    gbc.gridx = 3;
    pnlFiltros.add(txtFechaFinal, gbc);

    // =========================================
    // PANEL SUPERIOR
    // =========================================

    JPanel pnlSuperior = new JPanel(new BorderLayout(10, 15));
    pnlSuperior.setBackground(FONDO);

    pnlSuperior.add(pnlEncabezado, BorderLayout.NORTH);
    pnlSuperior.add(pnlFiltros, BorderLayout.CENTER);

    // =========================================
    // TABLA DE RESULTADOS
    // =========================================

    String[] columnas = {
        "Tipo",
        "Número de cuenta",
        "Descripción",
        "Importe"
    };

    DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    JTable tabla = new JTable(modelo);

    tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    tabla.setRowHeight(30);
    tabla.setForeground(TEXTO);
    tabla.setBackground(BLANCO);
    tabla.setGridColor(BORDE);
    tabla.setShowVerticalLines(false);
    tabla.setSelectionBackground(new Color(230, 216, 225));
    tabla.setSelectionForeground(TEXTO);

    tabla.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );
    tabla.getTableHeader().setBackground(MORADO);
    tabla.getTableHeader().setForeground(BLANCO);
    tabla.getTableHeader().setPreferredSize(
        new Dimension(0, 38)
    );
    tabla.getTableHeader().setReorderingAllowed(false);

    JScrollPane scrollTabla = new JScrollPane(tabla);
    scrollTabla.setBorder(BorderFactory.createLineBorder(BORDE));
    scrollTabla.getViewport().setBackground(BLANCO);

    // =========================================
    // RESULTADOS FINANCIEROS
    // =========================================

    JPanel pnlResultados = new JPanel(
        new GridLayout(2, 2, 12, 10)
    );
    pnlResultados.setBackground(FONDO);
    pnlResultados.setBorder(
        BorderFactory.createEmptyBorder(5, 0, 5, 0)
    );

    JLabel lblIngresos = crearEtiquetaResultado(
        "Total de ingresos", "RD$ 0.00"
    );

    JLabel lblCostos = crearEtiquetaResultado(
        "Total de costos", "RD$ 0.00"
    );

    JLabel lblGastos = crearEtiquetaResultado(
        "Total de gastos", "RD$ 0.00"
    );

    JLabel lblResultado = crearEtiquetaResultado(
        "Resultado del período", "RD$ 0.00"
    );

    pnlResultados.add(lblIngresos);
    pnlResultados.add(lblCostos);
    pnlResultados.add(lblGastos);
    pnlResultados.add(lblResultado);

    // =========================================
    // BOTONES
    // =========================================

    JPanel pnlBotones = new JPanel(
        new FlowLayout(FlowLayout.RIGHT, 10, 5)
    );
    pnlBotones.setBackground(FONDO);

    JButton btnConsultar = new JButton("Consultar");
    JButton btnLimpiar = new JButton("Limpiar");
    JButton btnImprimir = new JButton("Imprimir");

    estilizarBoton(btnConsultar);
    estilizarBoton(btnLimpiar);
    estilizarBoton(btnImprimir);

    // =========================================
    // IMPRESIÓN
    // =========================================

    btnImprimir.addActionListener(e -> {

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat("dd/MM/yyyy");

        String fechaInicial = txtFechaInicial.getDate() == null
                ? "No especificada"
                : formatoFecha.format(txtFechaInicial.getDate());

        String fechaFinal = txtFechaFinal.getDate() == null
                ? "No especificada"
                : formatoFecha.format(txtFechaFinal.getDate());

        String criterios =
                "Fecha inicial: " + fechaInicial
                + " | Fecha final: " + fechaFinal;

        String resumen =
                "Ingresos: " + obtenerTextoEtiqueta(lblIngresos)
                + " | Costos: " + obtenerTextoEtiqueta(lblCostos)
                + " | Gastos: " + obtenerTextoEtiqueta(lblGastos)
                + " | Resultado del período: "
                + obtenerTextoEtiqueta(lblResultado);

        ImpresionReportes.imprimirTabla(
                tabla,
                "ESTADO DE GANANCIAS Y PÉRDIDAS",
                criterios,
                resumen
        );
    });

    pnlBotones.add(btnConsultar);
    pnlBotones.add(btnLimpiar);
    pnlBotones.add(btnImprimir);

    pnlSuperior.add(pnlBotones, BorderLayout.SOUTH);

    // =========================================
    // PANEL INFERIOR
    // =========================================

    JPanel pnlInferior = new JPanel(new BorderLayout(10, 10));
    pnlInferior.setBackground(FONDO);
    pnlInferior.add(pnlResultados, BorderLayout.CENTER);

    // =========================================
    // ORGANIZACIÓN GENERAL
    // =========================================

    panel.add(pnlSuperior, BorderLayout.NORTH);
    panel.add(scrollTabla, BorderLayout.CENTER);
    panel.add(pnlInferior, BorderLayout.SOUTH);

    // =========================================
    // CONTROL PARA LIMPIAR FILTROS
    // =========================================

    final boolean[] limpiando = {false};

    // =========================================
    // LÓGICA DE CONSULTA
    // =========================================

    java.util.function.Consumer<Boolean> ejecutarConsulta = mostrarMensaje -> {

        modelo.setRowCount(0);

        // Restablecer indicadores
        actualizarEtiquetaResultado(
                lblIngresos, "Total de ingresos", 0
        );

        actualizarEtiquetaResultado(
                lblCostos, "Total de costos", 0
        );

        actualizarEtiquetaResultado(
                lblGastos, "Total de gastos", 0
        );

        actualizarEtiquetaResultado(
                lblResultado, "Resultado del período", 0
        );

        try {

            Date ini = txtFechaInicial.getDate();
            Date fin = txtFechaFinal.getDate();

            // Validar fechas
            if (ini != null && fin != null
                    && ConsultasContables.soloFecha(ini)
                            .after(ConsultasContables.soloFecha(fin))) {

                if (mostrarMensaje) {
                    JOptionPane.showMessageDialog(
                            panel,
                            "La fecha inicial no puede ser mayor que la fecha final.",
                            "Rango de fechas inválido",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

                return;
            }

            ConsultasContables.Resultado r =
                    ConsultasContables.calcular(ini, fin);

            double totIngresos = 0;
            double totCostos = 0;
            double totGastos = 0;

            // Recorrer los grupos:
            // 4 = Ingresos
            // 5 = Costos
            // 6 = Gastos

            for (int grupo = 4; grupo <= 6; grupo++) {

                for (CuentaContable c : r.cuentas) {

                    int numero = c.getNumeroCuenta();

                    ConsultasContables.Saldo s =
                            r.saldos.get(numero);

                    // Solo cuentas de detalle con movimientos
                    if (s == null
                            || r.grupo(numero) != grupo
                            || !ConsultasContables.esDetalle(c)) {
                        continue;
                    }

                    // Calcular el importe según su naturaleza contable
                    double importe =
                            ConsultasContables.balance(grupo, s);

                    // Agregar cuenta a la tabla
                    modelo.addRow(new Object[]{
                        ConsultasContables.nombreGrupo(grupo),
                        numero,
                        c.getDescripcion(),
                        ConsultasContables.dinero(importe)
                    });

                    // Acumular totales
                    if (grupo == 4) {
                        totIngresos += importe;
                    } else if (grupo == 5) {
                        totCostos += importe;
                    } else if (grupo == 6) {
                        totGastos += importe;
                    }
                }
            }

            // =========================================
            // CALCULAR RESULTADO DEL PERÍODO
            // =========================================

            double resultado =
                    totIngresos - totCostos - totGastos;

            // Actualizar indicadores
            actualizarEtiquetaResultado(
                    lblIngresos,
                    "Total de ingresos",
                    totIngresos
            );

            actualizarEtiquetaResultado(
                    lblCostos,
                    "Total de costos",
                    totCostos
            );

            actualizarEtiquetaResultado(
                    lblGastos,
                    "Total de gastos",
                    totGastos
            );

            actualizarEtiquetaResultado(
                    lblResultado,
                    resultado >= 0
                            ? "Resultado del período (ganancia)"
                            : "Resultado del período (pérdida)",
                    resultado
            );

            // Avisar si no hay movimientos
            if (mostrarMensaje && modelo.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                        panel,
                        "No se encontraron ingresos, costos ni gastos "
                        + "procesados para el período seleccionado.",
                        "Sin resultados",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    panel,
                    "No se pudo consultar el estado de ganancias y pérdidas:\n"
                    + ex.getMessage(),
                    "Error de consulta",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }
    };

    // =========================================
    // EVENTOS
    // =========================================

    // Consulta manual
    btnConsultar.addActionListener(e ->
            ejecutarConsulta.accept(true)
    );

    // Limpiar filtros
    btnLimpiar.addActionListener(e -> {

        limpiando[0] = true;

        txtFechaInicial.setDate(null);
        txtFechaFinal.setDate(null);

        limpiando[0] = false;

        ejecutarConsulta.accept(false);
    });

    // Cambios de fechas sin mostrar mensajes
    txtFechaInicial.addPropertyChangeListener("date", e -> {

        if (!limpiando[0]) {
            ejecutarConsulta.accept(false);
        }
    });

    txtFechaFinal.addPropertyChangeListener("date", e -> {

        if (!limpiando[0]) {
            ejecutarConsulta.accept(false);
        }
    });

    // Al entrar al módulo, consultar sin mostrar mensajes
    panel.addComponentListener(
        new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(
                    java.awt.event.ComponentEvent e) {

                ejecutarConsulta.accept(false);
            }
        }
    );

    // Consulta inicial sin mensajes
    ejecutarConsulta.accept(false);

    // =========================================
    // SCROLL GENERAL
    // =========================================

    JScrollPane scrollGeneral = new JScrollPane(panel);

    scrollGeneral.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );

    scrollGeneral.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
    );

    scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);
    scrollGeneral.setBorder(null);
    scrollGeneral.getViewport().setBackground(FONDO);

    JPanel contenedor = new JPanel(new BorderLayout());
    contenedor.setBackground(FONDO);
    contenedor.add(scrollGeneral, BorderLayout.CENTER);

    return contenedor;
}

private JLabel crearEtiquetaResultado(String titulo, String monto) {

    JLabel etiqueta = new JLabel(
        "<html><div style='padding:5px;'>"
        + "<span style='font-size:11px;'>" + titulo + "</span><br>"
        + "<span style='font-size:17px; font-weight:bold;'>"
        + monto + "</span></div></html>"
    );

    etiqueta.setOpaque(true);
    etiqueta.setBackground(BLANCO);
    etiqueta.setForeground(MORADO);
    etiqueta.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        )
    );

    return etiqueta;
}

private void actualizarEtiquetaTotal(JLabel etiqueta,
        String titulo, double monto) {

    etiqueta.setText("<html><b>" + titulo + "</b><br>RD$ "
            + ConsultasContables.dinero(monto) + "</html>");
}

private void actualizarEtiquetaResultado(JLabel etiqueta,
        String titulo, double monto) {

    etiqueta.setText(
        "<html><div style='padding:5px;'>"
        + "<span style='font-size:11px;'>" + titulo + "</span><br>"
        + "<span style='font-size:17px; font-weight:bold;'>RD$ "
        + ConsultasContables.dinero(monto) + "</span></div></html>");
}


private void estilizarBoton(JButton boton) {

    boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
    boton.setBackground(MORADO);
    boton.setForeground(BLANCO);
    boton.setFocusPainted(false);
    boton.setBorder(
        BorderFactory.createEmptyBorder(9, 18, 9, 18)
    );
    boton.setCursor(
        new Cursor(Cursor.HAND_CURSOR)
    );
}

    // CAMBIAR CONSULTA ACTIVA
    private void mostrarConsulta(
            String nombre,
            JButton boton) {

        cardLayout.show(pnlConsultas, nombre);

        seleccionarBoton(boton);
    }

    // ESTADO VISUAL DE LOS BOTONES
    private void seleccionarBoton(JButton seleccionado) {

        JButton[] botones = {
            btnCatalogo,
            btnTransacciones,
            btnBalanzaGeneral,
            btnBalanzaComprobacion,
            btnResumenGastos,
            btnEstadoGanancias
        };

        for (JButton boton : botones) {

            if (boton == seleccionado) {
                boton.setBackground(MORADO_OSCURO);
            } else {
                boton.setBackground(MORADO);
            }
        }
    }
    

    private JDateChooser crearSelectorFecha() {

        JDateChooser calendario = new JDateChooser();

        calendario.setDateFormatString("dd/MM/yyyy");
        calendario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        calendario.setPreferredSize(new Dimension(150, 30));

        return calendario;
    }
    
    private Date normalizarFecha(Date fecha) {

    if (fecha == null) {
        return null;
    }

    java.util.Calendar calendario =
            java.util.Calendar.getInstance();

    calendario.setTime(fecha);

    calendario.set(java.util.Calendar.HOUR_OF_DAY, 0);
    calendario.set(java.util.Calendar.MINUTE, 0);
    calendario.set(java.util.Calendar.SECOND, 0);
    calendario.set(java.util.Calendar.MILLISECOND, 0);

    return calendario.getTime();
}
    
    private String normalizarTipoDocumento(String tipo) {

    if (tipo == null) {
        return "";
    }

    return java.text.Normalizer
            .normalize(tipo.trim(), java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .replaceAll("\\s+", " ")
            .toLowerCase();
}
    
    private String obtenerTextoEtiqueta(JLabel etiqueta) {

    return etiqueta.getText()
            .replaceAll("<[^>]*>", " ")
            .replaceAll("\\s+", " ")
            .trim();
}

}
