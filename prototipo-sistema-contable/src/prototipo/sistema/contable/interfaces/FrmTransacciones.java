

package prototipo.sistema.contable.interfaces;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

import prototipo.sistema.contable.datos.ArchivoTransacciones;
import prototipo.sistema.contable.modelo.CabeceraTransaccion;
import prototipo.sistema.contable.modelo.DetalleTransaccion;

public class FrmTransacciones extends JPanel {

    // =====================================================
    // COLORES DEL SISTEMA
    // =====================================================

    private final Color FONDO = new Color(245, 241, 234);
    private final Color MORADO = new Color(89, 51, 75);
    private final Color BOTON = new Color(140, 90, 120);
    private final Color BLANCO = Color.WHITE;
    private final Color TEXTO = new Color(40, 35, 38);
    private final Color BORDE = new Color(215, 207, 210);

    // =====================================================
    // COMPONENTES PRINCIPALES
    // =====================================================

    private JPanel pnlPrincipal;
    private JPanel pnlListado;
    private JPanel pnlTotales;
    private JPanel pnlRegistro;
    private JPanel pnlDetalleCabecera;

    private JSplitPane splitPrincipal;

    // =====================================================
    // CAMPOS DE LA CABECERA
    // =====================================================

    private JTextField txtNumeroDoc;
    private JComboBox<String> cmbTipoDoc;
    private JTextField txtDescripcion;
    private JTextField txtFecha;
    private JTextField txtHora;
    private JTextField txtMonto;

    // =====================================================
    // CAMPOS DE LOS MOVIMIENTOS
    // =====================================================

    private JComboBox<String> cmbCuenta;
    private JTextField txtDebito;
    private JTextField txtCredito;
    private JTextField txtComentario;
    private JButton btnAgregar;

    private JTable tablaMovimientos;
    private DefaultTableModel modeloDetalles;

    // =====================================================
    // LISTADO DE TRANSACCIONES
    // =====================================================

    private JTable tablaTransacciones;
    private JTextField txtBuscar;

    private DefaultTableModel modeloTransacciones;
    private TableRowSorter<DefaultTableModel> ordenadorTransacciones;

    // =====================================================
    // DATOS TEMPORALES DE LA TRANSACCIÓN ACTUAL
    // =====================================================

    private List<DetalleTransaccion> detallesActuales =
            new ArrayList<>();

    private int secuenciaActual = 1;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public FrmTransacciones() {
        configurarPanel();
        inicializarComponentes();
        establecerFechaYHora();
    }

    // =====================================================
    // CONFIGURACIÓN DEL PANEL
    // =====================================================

    private void configurarPanel() {

        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    // =====================================================
    // INICIALIZAR COMPONENTES
    // =====================================================

    private void inicializarComponentes() {

        pnlPrincipal = new JPanel(new BorderLayout(10, 0));
        pnlPrincipal.setBackground(FONDO);

        pnlListado = crearPanelListado();
        pnlRegistro = crearPanelRegistro();

        splitPrincipal = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                pnlListado,
                pnlRegistro
        );

        splitPrincipal.setResizeWeight(0.30);
        splitPrincipal.setDividerSize(6);
        splitPrincipal.setBorder(null);
        splitPrincipal.setContinuousLayout(true);
        splitPrincipal.setBackground(FONDO);

        pnlPrincipal.add(splitPrincipal, BorderLayout.CENTER);

        JScrollPane scrollPrincipal = new JScrollPane(pnlPrincipal);

        scrollPrincipal.setBorder(null);
        scrollPrincipal.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollPrincipal.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        add(scrollPrincipal, BorderLayout.CENTER);
    }

    // =====================================================
    // PANEL IZQUIERDO: TRANSACCIONES REALIZADAS
    // =====================================================

    private JPanel crearPanelListado() {

        JPanel panel = new JPanel(new BorderLayout(0, 10));

        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));
        panel.setMinimumSize(new Dimension(260, 400));

        panel.add(
                crearTitulo("Transacciones Realizadas"),
                BorderLayout.NORTH
        );

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBackground(FONDO);

        // Buscador.
        JPanel pnlBusqueda = new JPanel(new BorderLayout(6, 0));
        pnlBusqueda.setBackground(FONDO);

        txtBuscar = new JTextField();
        txtBuscar.setToolTipText(
                "Buscar por documento, tipo, descripción o fecha"
        );
        txtBuscar.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtBuscar.setPreferredSize(new Dimension(100, 35));

        JButton btnFiltrar = crearBoton("Filtrar");
        btnFiltrar.setPreferredSize(new Dimension(90, 35));

        btnFiltrar.addActionListener(e -> filtrarTransacciones());
        txtBuscar.addActionListener(e -> filtrarTransacciones());

        pnlBusqueda.add(txtBuscar, BorderLayout.CENTER);
        pnlBusqueda.add(btnFiltrar, BorderLayout.EAST);

        contenido.add(pnlBusqueda, BorderLayout.NORTH);

        // Tabla principal.
        String[] columnas = {
            "N° Doc",
            "Tipo de transacción",
            "Descripción",
            "Fecha",
            "Monto",
            "Estatus"
        };

        tablaTransacciones = crearTabla(columnas, new Object[][]{});

        modeloTransacciones =
                (DefaultTableModel) tablaTransacciones.getModel();

        ordenadorTransacciones =
                new TableRowSorter<>(modeloTransacciones);

        tablaTransacciones.setRowSorter(ordenadorTransacciones);

        JScrollPane scrollLista = new JScrollPane(tablaTransacciones);
        scrollLista.setBorder(
                BorderFactory.createLineBorder(BORDE)
        );

        contenido.add(scrollLista, BorderLayout.CENTER);

        panel.add(contenido, BorderLayout.CENTER);

        // Indicadores visuales.
        pnlTotales = new JPanel(new GridLayout(1, 3, 5, 0));
        pnlTotales.setBackground(BLANCO);
        pnlTotales.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        new EmptyBorder(10, 5, 10, 5)
                )
        );

        pnlTotales.add(crearIndicador("Débito Acum.", "$0.00"));
        pnlTotales.add(crearIndicador("Crédito Acum.", "$0.00"));
        pnlTotales.add(crearIndicador("Balance", "$0.00"));

        panel.add(pnlTotales, BorderLayout.SOUTH);

        return panel;
    }

    // =====================================================
    // FILTRAR TRANSACCIONES
    // =====================================================

    private void filtrarTransacciones() {

        if (ordenadorTransacciones == null) {
            return;
        }

        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {
            ordenadorTransacciones.setRowFilter(null);
            return;
        }

        RowFilter<DefaultTableModel, Object> filtro =
                RowFilter.regexFilter(
                        "(?i)" + Pattern.quote(texto)
                );

        ordenadorTransacciones.setRowFilter(filtro);
    }

    // =====================================================
    // INDICADORES
    // =====================================================

    private JPanel crearIndicador(String titulo, String valor) {

        JPanel indicador = new JPanel(new BorderLayout(0, 5));

        indicador.setBackground(BLANCO);
        indicador.setBorder(new EmptyBorder(2, 3, 2, 3));

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTitulo.setForeground(TEXTO);

        JLabel lblValor = new JLabel(valor, SwingConstants.CENTER);
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblValor.setForeground(MORADO);

        if (titulo.equals("Balance")) {
            lblValor.setForeground(new Color(45, 115, 65));
        }

        indicador.add(lblTitulo, BorderLayout.NORTH);
        indicador.add(lblValor, BorderLayout.CENTER);

        return indicador;
    }

    // =====================================================
    // PANEL DERECHO: REGISTRO DE TRANSACCIÓN
    // =====================================================

    private JPanel crearPanelRegistro() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel lblTitulo = crearTitulo("Registro de Transacción");
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lblTitulo);
        panel.add(Box.createVerticalStrut(10));

        JPanel pnlFormulario = crearContenedor();
        pnlFormulario.setLayout(new BorderLayout(0, 10));
        pnlFormulario.setBorder(new EmptyBorder(12, 12, 12, 12));

        pnlFormulario.add(
                crearFormularioDocumento(),
                BorderLayout.NORTH
        );

        pnlFormulario.add(
                crearPanelMovimientos(),
                BorderLayout.CENTER
        );

        pnlFormulario.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlFormulario.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 550)
        );

        panel.add(pnlFormulario);
        panel.add(Box.createVerticalStrut(12));

        pnlDetalleCabecera = crearPanelDetalleCabecera();
        pnlDetalleCabecera.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(pnlDetalleCabecera);

        return panel;
    }

    // =====================================================
    // COMBO DE CUENTAS CONTABLES
    // SOLO CUENTAS DE TIPO DETALLE
    // =====================================================

    private JComboBox<String> crearComboCuentas() {

        JComboBox<String> combo = new JComboBox<>();

        combo.setEditable(false);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setPreferredSize(new Dimension(150, 34));

        combo.addItem("Seleccione una cuenta...");

        for (String cuenta :
                FrmCatalogoCuentasPanel.obtenerCuentasDetalle()) {

            combo.addItem(cuenta);
        }

        return combo;
    }

    // =====================================================
    // FORMULARIO DE DATOS GENERALES DEL DOCUMENTO
    // =====================================================

    private JPanel crearFormularioDocumento() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BLANCO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        txtNumeroDoc = crearCampo();

        String[] tiposDocumento = {
            "Seleccione tipo de documento",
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
        };

        cmbTipoDoc = new JComboBox<>(tiposDocumento);
        cmbTipoDoc.setFont(new Font("SansSerif", Font.PLAIN, 13));

        txtDescripcion = crearCampo();
        txtFecha = crearCampo();
        txtHora = crearCampo();
        txtMonto = crearCampo();

        txtFecha.setEditable(false);
        txtHora.setEditable(false);
        txtMonto.setEditable(false);

        txtMonto.setHorizontalAlignment(SwingConstants.RIGHT);

        agregarCampo(panel, gbc, "N° Doc:", txtNumeroDoc, 0, 0);
        agregarCampo(panel, gbc, "Fecha:", txtFecha, 2, 0);

        agregarCampo(panel, gbc, "Tipo Doc:", cmbTipoDoc, 0, 1);
        agregarCampo(panel, gbc, "Hora:", txtHora, 2, 1);

        agregarCampo(panel, gbc, "Descripción:", txtDescripcion, 0, 2);

        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(crearEtiqueta("Monto:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1;
        panel.add(txtMonto, gbc);

        return panel;
    }

    // =====================================================
    // PANEL PARA AGREGAR MOVIMIENTOS
    // =====================================================

    private JPanel crearPanelMovimientos() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BLANCO);
        panel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        // Campos del detalle.
        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setBackground(BLANCO);
        panelCampos.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDE),
                        "Detalle de la transacción"
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        cmbCuenta = crearComboCuentas();
        txtDebito = crearCampo();
        txtCredito = crearCampo();
        txtComentario = crearCampo();

        txtDebito.setHorizontalAlignment(SwingConstants.RIGHT);
        txtCredito.setHorizontalAlignment(SwingConstants.RIGHT);

        agregarControlDebitoCredito(txtDebito, txtCredito);

        // Primera fila: cuenta y comentario.
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        panelCampos.add(crearEtiqueta("Cuenta contable"), gbc);

        gbc.gridx = 1;
        panelCampos.add(crearEtiqueta("Comentario"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panelCampos.add(cmbCuenta, gbc);

        gbc.gridx = 1;
        panelCampos.add(txtComentario, gbc);

        // Segunda fila: débito y crédito.
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelCampos.add(crearEtiqueta("Débito"), gbc);

        gbc.gridx = 1;
        panelCampos.add(crearEtiqueta("Crédito"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panelCampos.add(txtDebito, gbc);

        gbc.gridx = 1;
        panelCampos.add(txtCredito, gbc);

        // Botón agregar.
        btnAgregar = crearBoton(" + Agregar");
        btnAgregar.addActionListener(e -> agregarDetalle());

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;

        panelCampos.add(btnAgregar, gbc);

        // Tabla de movimientos.
        String[] columnas = {
            "Secuencia",
            "Cuenta",
            "Débito",
            "Crédito",
            "Comentario"
        };

        tablaMovimientos = crearTabla(columnas, new Object[][]{});

        modeloDetalles =
                (DefaultTableModel) tablaMovimientos.getModel();

        JScrollPane scrollTabla = new JScrollPane(tablaMovimientos);

        scrollTabla.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDE),
                        "Movimientos agregados"
                )
        );

        // Botones inferiores.
        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        panelBotones.setBackground(BLANCO);

        JButton btnGuardar = crearBoton("Guardar");
        JButton btnLimpiar = crearBoton("Limpiar");

        btnGuardar.addActionListener(e -> guardarTransaccion());
        btnLimpiar.addActionListener(e -> limpiarTransaccion());

        panelBotones.add(btnLimpiar);
        panelBotones.add(btnGuardar);

        panel.add(panelCampos, BorderLayout.NORTH);
        panel.add(scrollTabla, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    // =====================================================
    // AGREGAR UN DETALLE A LA TRANSACCIÓN
    // =====================================================

    private void agregarDetalle() {

        Object seleccion = cmbCuenta.getSelectedItem();

        if (seleccion == null
                || seleccion.toString().equals("Seleccione una cuenta...")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una cuenta contable.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String textoCuenta = seleccion.toString().trim();
        String numeroTexto = textoCuenta.split("\\s*-\\s*")[0];

        int numeroCuenta;

        try {
            numeroCuenta = Integer.parseInt(numeroTexto);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una cuenta válida de la lista.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Verificar que la cuenta exista, esté activa y sea Detalle.
        try {

            ArchivoTransacciones archivo = new ArchivoTransacciones();

            if (!archivo.cuentaValida(numeroCuenta)) {
                JOptionPane.showMessageDialog(
                        this,
                        "La cuenta seleccionada no está disponible "
                        + "para realizar movimientos.",
                        "Validación",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo verificar la cuenta: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String numeroDocumento = txtNumeroDoc.getText().trim();

        if (numeroDocumento.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Introduzca primero el número del documento.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            txtNumeroDoc.requestFocus();
            return;
        }

        double debito;
        double credito;

        try {

            String textoDebito = txtDebito.getText().trim();
            String textoCredito = txtCredito.getText().trim();

            debito = textoDebito.isEmpty()
                    ? 0 : Double.parseDouble(textoDebito);

            credito = textoCredito.isEmpty()
                    ? 0 : Double.parseDouble(textoCredito);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Introduzca valores numéricos válidos.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (debito < 0 || credito < 0
                || (debito == 0 && credito == 0)
                || (debito > 0 && credito > 0)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Introduzca un valor en débito o crédito, "
                    + "pero no en ambos.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String comentario = txtComentario.getText().trim();

        DetalleTransaccion detalle = new DetalleTransaccion(
                numeroDocumento,
                secuenciaActual,
                numeroCuenta,
                debito,
                credito,
                comentario
        );

        detallesActuales.add(detalle);

        modeloDetalles.addRow(new Object[]{
            secuenciaActual,
            textoCuenta,
            String.format("%.2f", debito),
            String.format("%.2f", credito),
            comentario
        });

        secuenciaActual++;

        // Actualizar el monto de la cabecera.
        actualizarMonto();

        // Limpiar los campos del detalle.
        txtDebito.setText("");
        txtCredito.setText("");
        txtComentario.setText("");

        txtDebito.setEnabled(true);
        txtCredito.setEnabled(true);

        cmbCuenta.setSelectedIndex(0);
    }

    // =====================================================
    // CALCULAR EL MONTO AUTOMÁTICAMENTE
    // =====================================================

    private void actualizarMonto() {

        double totalDebito = 0;

        for (DetalleTransaccion detalle : detallesActuales) {
            totalDebito += detalle.getDebito();
        }

        txtMonto.setText(String.format("%.2f", totalDebito));
    }

    // =====================================================
    // CONTROLAR LOS CAMPOS DE DÉBITO Y CRÉDITO
    // =====================================================

    private void agregarControlDebitoCredito(
            JTextField campoDebito,
            JTextField campoCredito) {

        DocumentListener listener = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarEstadoDebitoCredito();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarEstadoDebitoCredito();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarEstadoDebitoCredito();
            }
        };

        campoDebito.getDocument().addDocumentListener(listener);
        campoCredito.getDocument().addDocumentListener(listener);
    }

    private void actualizarEstadoDebitoCredito() {

        if (txtDebito == null || txtCredito == null) {
            return;
        }

        boolean hayDebito = !txtDebito.getText().trim().isEmpty();
        boolean hayCredito = !txtCredito.getText().trim().isEmpty();

        txtCredito.setEnabled(!hayDebito);
        txtDebito.setEnabled(!hayCredito);
    }

    // =====================================================
    // GUARDAR LA TRANSACCIÓN
    // =====================================================

    private void guardarTransaccion() {

        String numeroDocumento = txtNumeroDoc.getText().trim();
        String tipoDocumento = cmbTipoDoc.getSelectedItem() == null
                ? ""
                : cmbTipoDoc.getSelectedItem().toString().trim();

        String descripcion = txtDescripcion.getText().trim();
        String fecha = txtFecha.getText().trim();
        String hora = txtHora.getText().trim();

        if (numeroDocumento.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Introduzca el número del documento."
            );
            txtNumeroDoc.requestFocus();
            return;
        }

        if (tipoDocumento.isEmpty()
                || tipoDocumento.equals("Seleccione tipo de documento")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione el tipo de documento."
            );
            cmbTipoDoc.requestFocus();
            return;
        }

        if (descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Introduzca una descripción para la transacción."
            );
            txtDescripcion.requestFocus();
            return;
        }

        if (detallesActuales.size() < 2) {
            JOptionPane.showMessageDialog(
                    this,
                    "La transacción debe tener al menos dos detalles."
            );
            return;
        }

        double totalDebito = 0;
        double totalCredito = 0;

        for (DetalleTransaccion detalle : detallesActuales) {
            totalDebito += detalle.getDebito();
            totalCredito += detalle.getCredito();
        }

        if (Math.abs(totalDebito - totalCredito) > 0.001) {
            JOptionPane.showMessageDialog(
                    this,
                    "La transacción no está cuadrada.\n"
                    + "Total débito: " + totalDebito + "\n"
                    + "Total crédito: " + totalCredito,
                    "Transacción descuadrada",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // El monto de la cabecera corresponde al total del débito.
        double monto = totalDebito;

        try {

            // La transacción queda pendiente de procesamiento.
            CabeceraTransaccion cabecera = new CabeceraTransaccion(
                    numeroDocumento,
                    tipoDocumento,
                    fecha,
                    hora,
                    descripcion,
                    monto,
                    "",
                    false
            );

            ArchivoTransacciones archivo = new ArchivoTransacciones();

            archivo.guardarTransaccion(cabecera, detallesActuales);

            // Mostrar la transacción en el listado.
            modeloTransacciones.addRow(new Object[]{
                numeroDocumento,
                tipoDocumento,
                descripcion,
                fecha,
                String.format("%.2f", monto),
                "Pendiente"
            });

            JOptionPane.showMessageDialog(
                    this,
                    "La transacción se guardó correctamente.\n"
                    + "Quedó pendiente para el cierre diario.",
                    "Transacción guardada",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarTransaccion();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo guardar la transacción:\n"
                    + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // LIMPIAR EL FORMULARIO
    // =====================================================

    private void limpiarTransaccion() {

        txtNumeroDoc.setText("");
        cmbTipoDoc.setSelectedIndex(0);
        txtDescripcion.setText("");

        establecerFechaYHora();

        txtMonto.setText("");

        txtDebito.setText("");
        txtCredito.setText("");
        txtComentario.setText("");

        txtDebito.setEnabled(true);
        txtCredito.setEnabled(true);

        if (cmbCuenta.getItemCount() > 0) {
            cmbCuenta.setSelectedIndex(0);
        }

        // Eliminar los detalles temporales.
        detallesActuales.clear();
        secuenciaActual = 1;

        // Limpiar la tabla.
        modeloDetalles.setRowCount(0);
    }

    // =====================================================
    // ESTABLECER FECHA Y HORA ACTUALES
    // =====================================================

    private void establecerFechaYHora() {

        if (txtFecha == null || txtHora == null) {
            return;
        }

        Date ahora = new Date();

        SimpleDateFormat formatoFecha =
                new SimpleDateFormat("dd/MM/yyyy");

        SimpleDateFormat formatoHora =
                new SimpleDateFormat("hh:mm a");

        txtFecha.setText(formatoFecha.format(ahora));
        txtHora.setText(formatoHora.format(ahora));
    }

    // =====================================================
    // PANEL DE DETALLE DE CABECERA
    // =====================================================

    private JPanel crearPanelDetalleCabecera() {

        JPanel panel = crearContenedor();
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        panel.add(
                crearTitulo("Detalle de cabecera"),
                BorderLayout.NORTH
        );

        JPanel pnlInformacion = new JPanel(new GridBagLayout());
        pnlInformacion.setBackground(BLANCO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNumero = crearCampo();
        JTextField txtTipo = crearCampo();
        JTextField txtFechaDetalle = crearCampo();
        JTextField txtHoraDetalle = crearCampo();
        JTextField txtMontoDetalle = crearCampo();

        txtNumero.setEditable(false);
        txtTipo.setEditable(false);
        txtFechaDetalle.setEditable(false);
        txtHoraDetalle.setEditable(false);
        txtMontoDetalle.setEditable(false);

        txtMontoDetalle.setHorizontalAlignment(SwingConstants.RIGHT);

        agregarCampo(
                pnlInformacion, gbc,
                "N° Documento:", txtNumero, 0, 0
        );

        agregarCampo(
                pnlInformacion, gbc,
                "Tipo Documento:", txtTipo, 2, 0
        );

        agregarCampo(
                pnlInformacion, gbc,
                "Fecha:", txtFechaDetalle, 0, 1
        );

        agregarCampo(
                pnlInformacion, gbc,
                "Hora:", txtHoraDetalle, 2, 1
        );

        agregarCampo(
                pnlInformacion, gbc,
                "Monto:", txtMontoDetalle, 0, 2
        );

        String[] columnas = {
            "Sec.",
            "Cuenta catálogo",
            "Descripción",
            "Débito",
            "Crédito"
        };

        JTable tablaDetalle = crearTabla(columnas, new Object[][]{});

        JScrollPane scrollDetalle = new JScrollPane(tablaDetalle);
        scrollDetalle.setPreferredSize(new Dimension(600, 150));
        scrollDetalle.setBorder(
                BorderFactory.createLineBorder(BORDE)
        );

        JPanel pnlContenido = new JPanel(
                new BorderLayout(0, 10)
        );

        pnlContenido.setBackground(BLANCO);
        pnlContenido.add(pnlInformacion, BorderLayout.NORTH);
        pnlContenido.add(scrollDetalle, BorderLayout.CENTER);

        panel.add(pnlContenido, BorderLayout.CENTER);

        JPanel pnlTotalesDetalle = new JPanel(
                new GridLayout(1, 3, 10, 0)
        );

        pnlTotalesDetalle.setBackground(BLANCO);

        pnlTotalesDetalle.add(crearIndicador("Total Débito", "$0.00"));
        pnlTotalesDetalle.add(crearIndicador("Total Crédito", "$0.00"));
        pnlTotalesDetalle.add(crearIndicador("Diferencia", "$0.00"));

        panel.add(pnlTotalesDetalle, BorderLayout.SOUTH);

        panel.setPreferredSize(new Dimension(600, 370));
        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 400)
        );

        return panel;
    }

    // =====================================================
    // MÉTODO AUXILIAR PARA DISTRIBUIR CAMPOS
    // =====================================================

    private void agregarCampo(
            JPanel panel,
            GridBagConstraints gbc,
            String etiqueta,
            Component componente,
            int columna,
            int fila) {

        JLabel lbl = crearEtiqueta(etiqueta);

        gbc.gridy = fila;
        gbc.gridx = columna;
        gbc.gridwidth = 1;
        gbc.weightx = 0;

        panel.add(lbl, gbc);

        gbc.gridx = columna + 1;
        gbc.weightx = 1;

        panel.add(componente, gbc);
    }

    // =====================================================
    // CREAR CAMPOS DE TEXTO
    // =====================================================

    private JTextField crearCampo() {

        JTextField campo = new JTextField();

        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setBackground(BLANCO);
        campo.setForeground(TEXTO);

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        new EmptyBorder(5, 8, 5, 8)
                )
        );

        campo.setPreferredSize(new Dimension(120, 34));

        return campo;
    }

    // =====================================================
    // CREAR ETIQUETAS
    // =====================================================

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 13));
        etiqueta.setForeground(TEXTO);

        return etiqueta;
    }

    // =====================================================
    // CREAR BOTONES
    // =====================================================

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setForeground(BLANCO);
        boton.setBackground(BOTON);

        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);

        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(105, 34));

        return boton;
    }

    // =====================================================
    // CREAR TABLAS
    // =====================================================

    private JTable crearTabla(
            String[] columnas,
            Object[][] datos) {

        DefaultTableModel modelo = new DefaultTableModel(
                datos,
                columnas
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);

        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.setRowHeight(32);

        tabla.setBackground(BLANCO);
        tabla.setForeground(TEXTO);
        tabla.setGridColor(BORDE);

        tabla.setSelectionBackground(new Color(225, 210, 220));
        tabla.setSelectionForeground(TEXTO);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        DefaultTableCellRenderer renderEncabezado =
                new DefaultTableCellRenderer();

        renderEncabezado.setBackground(MORADO);
        renderEncabezado.setForeground(BLANCO);
        renderEncabezado.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        renderEncabezado.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        tabla.getTableHeader().setDefaultRenderer(
                renderEncabezado
        );

        tabla.getTableHeader().setPreferredSize(
                new Dimension(0, 35)
        );

        return tabla;
    }

    // =====================================================
    // CONTENEDOR GENERAL
    // =====================================================

    private JPanel crearContenedor() {

        JPanel panel = new JPanel();

        panel.setBackground(BLANCO);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        new EmptyBorder(10, 10, 10, 10)
                )
        );

        return panel;
    }

    // =====================================================
    // TÍTULOS DE SECCIONES
    // =====================================================

    private JLabel crearTitulo(String texto) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 19));
        etiqueta.setForeground(MORADO);

        return etiqueta;
    }
}
