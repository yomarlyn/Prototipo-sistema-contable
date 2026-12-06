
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

import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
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

public class FrmTransacciones extends JPanel {

    // =====================================================
    // COLORES DEL SISTEMA CONSULT
    // =====================================================

    private final Color FONDO = new Color(245, 241, 234);
    private final Color MORADO = new Color(89, 51, 75);
    private final Color BOTON = new Color(140, 90, 120);
    private final Color BLANCO = Color.WHITE;
    private final Color TEXTO = new Color(40, 35, 38);
    private final Color BORDE = new Color(215, 207, 210);

    // =====================================================
    // PANELES Y COMPONENTES PRINCIPALES
    // =====================================================

    private JPanel pnlPrincipal;
    private JPanel pnlListado;
    private JPanel pnlTotales;
    private JPanel pnlRegistro;
    private JPanel pnlDetalleCabecera;

    private JTable tablaTransacciones;
    private JTextField txtBuscar;

    private DefaultTableModel modeloTransacciones;
    private TableRowSorter<DefaultTableModel> ordenadorTransacciones;

    private JSplitPane splitPrincipal;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public FrmTransacciones() {
        configurarPanel();
        inicializarComponentes();
    }

    // =====================================================
    // CONFIGURACIÓN DEL PANEL PRINCIPAL
    // =====================================================

    private void configurarPanel() {

        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    // =====================================================
    // INICIALIZACIÓN DE COMPONENTES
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

        JLabel lblTitulo = crearTitulo("Transacciones Realizadas");

        panel.add(lblTitulo, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBackground(FONDO);

        // BUSCADOR

        JPanel pnlBusqueda = new JPanel(new BorderLayout(6, 0));
        pnlBusqueda.setBackground(FONDO);

        txtBuscar = new JTextField();

        txtBuscar.setToolTipText(
                "Buscar por documento, tipo, descripción, fecha o estatus"
        );

        txtBuscar.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtBuscar.setPreferredSize(new Dimension(100, 35));

        JButton btnFiltrar = crearBoton("Filtrar");

        btnFiltrar.setPreferredSize(new Dimension(90, 35));
        btnFiltrar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnFiltrar.addActionListener(e -> filtrarTransacciones());

        txtBuscar.addActionListener(e -> filtrarTransacciones());

        pnlBusqueda.add(txtBuscar, BorderLayout.CENTER);
        pnlBusqueda.add(btnFiltrar, BorderLayout.EAST);

        contenido.add(pnlBusqueda, BorderLayout.NORTH);

        // TABLA DE TRANSACCIONES

        String[] columnas = {
            "N° Doc",
            "Tipo de transacción",
            "Descripción",
            "Fecha de realización",
            "Monto",
            "Estatus"
        };

        Object[][] datos = {};

        tablaTransacciones = crearTabla(columnas, datos);

        modeloTransacciones =
                (DefaultTableModel) tablaTransacciones.getModel();

        ordenadorTransacciones =
                new TableRowSorter<>(modeloTransacciones);

        tablaTransacciones.setRowSorter(ordenadorTransacciones);

        JScrollPane scrollLista = new JScrollPane(tablaTransacciones);

        scrollLista.setBorder(
                BorderFactory.createLineBorder(BORDE)
        );

        scrollLista.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        scrollLista.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        contenido.add(scrollLista, BorderLayout.CENTER);

        panel.add(contenido, BorderLayout.CENTER);

        // INDICADORES INFERIORES

        pnlTotales = new JPanel(new GridLayout(1, 3, 5, 0));

        pnlTotales.setBackground(BLANCO);

        pnlTotales.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        new EmptyBorder(10, 5, 10, 5)
                )
        );

        pnlTotales.add(
                crearIndicador("Débito Acum.", "$12,450.00")
        );

        pnlTotales.add(
                crearIndicador("Crédito Acum.", "$12,450.00")
        );

        pnlTotales.add(
                crearIndicador("Balance", "$0.00")
        );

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
    // TARJETAS INDIVIDUALES DEL LISTADO
    // =====================================================

    private JPanel crearTarjetaTransaccion(
            String numero,
            String fecha,
            String estado) {

        JPanel tarjeta = new JPanel(new BorderLayout(5, 5));

        tarjeta.setBackground(BLANCO);

        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, BORDE
                        ),
                        new EmptyBorder(8, 10, 8, 10)
                )
        );

        tarjeta.setPreferredSize(new Dimension(250, 68));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        JPanel pnlSuperior = new JPanel(new GridLayout(1, 3));
        pnlSuperior.setBackground(BLANCO);

        pnlSuperior.add(new JLabel("N° Doc"));
        pnlSuperior.add(new JLabel("Fecha"));
        pnlSuperior.add(new JLabel("Estado"));

        JPanel pnlInferior = new JPanel(new GridLayout(1, 3));
        pnlInferior.setBackground(BLANCO);

        JLabel lblNumero = new JLabel(numero);
        JLabel lblFecha = new JLabel(fecha);

        JLabel lblEstado = new JLabel(estado);

        lblEstado.setHorizontalAlignment(SwingConstants.CENTER);
        lblEstado.setOpaque(true);

        if (estado.equalsIgnoreCase("Procesado")) {

            lblEstado.setBackground(new Color(210, 239, 216));
            lblEstado.setForeground(new Color(30, 110, 65));

        } else {

            lblEstado.setBackground(new Color(250, 226, 190));
            lblEstado.setForeground(new Color(130, 85, 25));
        }

        lblEstado.setBorder(new EmptyBorder(3, 3, 3, 3));

        pnlInferior.add(lblNumero);
        pnlInferior.add(lblFecha);
        pnlInferior.add(lblEstado);

        tarjeta.add(pnlSuperior, BorderLayout.NORTH);
        tarjeta.add(pnlInferior, BorderLayout.CENTER);

        return tarjeta;
    }

    // =====================================================
    // INDICADORES DE DÉBITO, CRÉDITO Y BALANCE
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

        // FORMULARIO

        JPanel pnlFormulario = crearContenedor();

        pnlFormulario.setLayout(new BorderLayout(0, 10));
        pnlFormulario.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel pnlDatos = crearFormularioDocumento();

        pnlFormulario.add(pnlDatos, BorderLayout.NORTH);

        JPanel pnlMovimientos = crearPanelMovimientos();

        pnlFormulario.add(pnlMovimientos, BorderLayout.CENTER);

        pnlFormulario.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlFormulario.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 550)
        );

        panel.add(pnlFormulario);
        panel.add(Box.createVerticalStrut(12));

        // DETALLE DE CABECERA

        pnlDetalleCabecera = crearPanelDetalleCabecera();

        pnlDetalleCabecera.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(pnlDetalleCabecera);

        return panel;
    }

    // =====================================================
    // COMBOBOX DE CUENTAS CONTABLES
    // SOLO CUENTAS DE TIPO DETALLE
    // =====================================================

    private JComboBox<String> crearComboCuentas() {

        JComboBox<String> cmbCuenta = new JComboBox<>();

        cmbCuenta.setEditable(true);

        cmbCuenta.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        cmbCuenta.setPreferredSize(new Dimension(150, 34));

        for (String cuenta :
                FrmCatalogoCuentasPanel.obtenerCuentasDetalle()) {

            cmbCuenta.addItem(cuenta);
        }

        return cmbCuenta;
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

        JTextField txtNumeroDoc = crearCampo();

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

        JComboBox<String> cmbTipoDoc =
                new JComboBox<>(tiposDocumento);

        cmbTipoDoc.setEditable(true);

        cmbTipoDoc.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        JTextField txtDescripcion = crearCampo();
        JTextField txtFecha = crearCampo();
        JTextField txtHora = crearCampo();
        JTextField txtMonto = crearCampo();

        // VALORES ILUSTRATIVOS

        txtFecha.setText("06/12/2026");
        txtHora.setText("09:00 AM");

        txtFecha.setEditable(false);
        txtHora.setEditable(false);

        txtMonto.setHorizontalAlignment(SwingConstants.RIGHT);

        // FILA 1

        agregarCampo(
                panel, gbc, "N° Doc:",
                txtNumeroDoc, 0, 0
        );

        agregarCampo(
                panel, gbc, "Fecha:",
                txtFecha, 2, 0
        );

        // FILA 2

        agregarCampo(
                panel, gbc, "Tipo Doc:",
                cmbTipoDoc, 0, 1
        );

        agregarCampo(
                panel, gbc, "Hora:",
                txtHora, 2, 1
        );

        // FILA 3

        agregarCampo(
                panel, gbc, "Descripción:",
                txtDescripcion, 0, 2
        );

        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;

        JLabel lblMonto = crearEtiqueta("Monto:");

        panel.add(lblMonto, gbc);

        gbc.gridx = 3;
        gbc.weightx = 1;

        panel.add(txtMonto, gbc);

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
    // CREACIÓN DE ETIQUETAS
    // =====================================================

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        etiqueta.setForeground(TEXTO);

        return etiqueta;
    }

    // =====================================================
    // CREACIÓN DE CAMPOS DE TEXTO
    // =====================================================

    private JTextField crearCampo() {

        JTextField campo = new JTextField();

        campo.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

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
    // PANEL PARA AGREGAR MOVIMIENTOS
    // =====================================================

    private JPanel crearPanelMovimientos() {

        JPanel panel = new JPanel(new BorderLayout(0, 10));

        panel.setBackground(BLANCO);

        // CAMPOS DE ENTRADA

        JPanel pnlEntrada = new JPanel(new GridBagLayout());

        pnlEntrada.setBackground(BLANCO);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        JComboBox<String> cmbCuenta = crearComboCuentas();

        JTextField txtDebito = crearCampo();

        txtDebito.setHorizontalAlignment(SwingConstants.RIGHT);

        JTextField txtCredito = crearCampo();

        txtCredito.setHorizontalAlignment(SwingConstants.RIGHT);

        agregarControlDebitoCredito(txtDebito, txtCredito);

        JTextField txtComentario = crearCampo();

        JButton btnAgregar = crearBoton(" + Agregar");

        // DISTRIBUCIÓN DE CAMPOS

        agregarCampo(
                pnlEntrada, gbc, "N° Cuenta:",
                cmbCuenta, 0, 0
        );

        agregarCampo(
                pnlEntrada, gbc, "Débito:",
                txtDebito, 2, 0
        );

        agregarCampo(
                pnlEntrada, gbc, "Crédito:",
                txtCredito, 4, 0
        );

        agregarCampo(
                pnlEntrada, gbc, "Comentario:",
                txtComentario, 6, 0
        );

        gbc.gridx = 8;
        gbc.gridy = 0;
        gbc.weightx = 0;

        pnlEntrada.add(btnAgregar, gbc);

        panel.add(pnlEntrada, BorderLayout.NORTH);

        // TABLA DE MOVIMIENTOS DE EJEMPLO

        String[] columnas = {
            "N° Doc",
            "Sec.",
            "Cuenta catálogo",
            "Valor débito",
            "Valor crédito",
            "Comentario"
        };

        Object[][] datos = {
            
        };

        JTable tabla = crearTabla(columnas, datos);

        JScrollPane scrollTabla = new JScrollPane(tabla);

        scrollTabla.setPreferredSize(new Dimension(600, 160));

        panel.add(scrollTabla, BorderLayout.CENTER);

        // BOTONES INFERIORES

        JPanel pnlBotones = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        pnlBotones.setBackground(BLANCO);

        JButton btnGuardar = crearBoton("Guardar");
        JButton btnLimpiar = crearBoton("Limpiar");

        pnlBotones.add(btnGuardar);
        pnlBotones.add(btnLimpiar);

        panel.add(pnlBotones, BorderLayout.SOUTH);

        return panel;
    }

    // =====================================================
    // CONTROL DE CAMPOS DÉBITO Y CRÉDITO
    // =====================================================

    private void agregarControlDebitoCredito(
            JTextField txtDebito,
            JTextField txtCredito) {

        DocumentListener listenerDebito = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                controlarDebitoCredito(txtDebito, txtCredito);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                controlarDebitoCredito(txtDebito, txtCredito);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                controlarDebitoCredito(txtDebito, txtCredito);
            }
        };

        DocumentListener listenerCredito = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                controlarDebitoCredito(txtCredito, txtDebito);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                controlarDebitoCredito(txtCredito, txtDebito);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                controlarDebitoCredito(txtCredito, txtDebito);
            }
        };

        txtDebito.getDocument().addDocumentListener(listenerDebito);

        txtCredito.getDocument().addDocumentListener(listenerCredito);
    }

    private void controlarDebitoCredito(
            JTextField campoActual,
            JTextField campoContrario) {

        boolean tieneContenido =
                !campoActual.getText().trim().isEmpty();

        campoContrario.setEnabled(!tieneContenido);
    }

    // =====================================================
    // ESTILO DE BOTONES
    // =====================================================

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        boton.setForeground(BLANCO);
        boton.setBackground(BOTON);

        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        boton.setPreferredSize(new Dimension(105, 34));

        return boton;
    }

    // =====================================================
    // CREACIÓN Y ESTILO DE TABLAS
    // =====================================================

    private JTable crearTabla(
            String[] columnas,
            Object[][] datos) {

        DefaultTableModel modelo = new DefaultTableModel(
                datos,
                columnas
        ) {

            @Override
            public boolean isCellEditable(
                    int fila,
                    int columna) {

                return false;
            }
        };

        JTable tabla = new JTable(modelo);

        tabla.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        tabla.setRowHeight(32);

        tabla.setBackground(BLANCO);
        tabla.setForeground(TEXTO);
        tabla.setGridColor(BORDE);

        tabla.setSelectionBackground(
                new Color(225, 210, 220)
        );

        tabla.setSelectionForeground(TEXTO);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // ENCABEZADO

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
    // PANEL: DETALLE DE CABECERA
    // =====================================================

    private JPanel crearPanelDetalleCabecera() {

        JPanel panel = crearContenedor();

        panel.setLayout(new BorderLayout(0, 12));

        panel.setBorder(
                new EmptyBorder(12, 12, 12, 12)
        );

        // TÍTULO

        JLabel lblTitulo = crearTitulo("Detalle de cabecera");

        panel.add(lblTitulo, BorderLayout.NORTH);

        // INFORMACIÓN GENERAL

        JPanel pnlInformacion = new JPanel(new GridBagLayout());

        pnlInformacion.setBackground(BLANCO);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 6, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNumero = crearCampo();
        JTextField txtTipo = crearCampo();
        JTextField txtFecha = crearCampo();
        JTextField txtHora = crearCampo();
        JTextField txtMonto = crearCampo();

        // DATOS ILUSTRATIVOS

        txtNumero.setText("DOC-00124");
        txtTipo.setText("Ingreso");
        txtFecha.setText("05/12/2026");
        txtHora.setText("10:30 AM");
        txtMonto.setText("$12,450.00");

        // SOLO LECTURA

        txtNumero.setEditable(false);
        txtTipo.setEditable(false);
        txtFecha.setEditable(false);
        txtHora.setEditable(false);
        txtMonto.setEditable(false);

        txtMonto.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        // FILA 1

        agregarCampo(
                pnlInformacion, gbc,
                "N° Documento:", txtNumero, 0, 0
        );

        agregarCampo(
                pnlInformacion, gbc,
                "Tipo Documento:", txtTipo, 2, 0
        );

        // FILA 2

        agregarCampo(
                pnlInformacion, gbc,
                "Fecha:", txtFecha, 0, 1
        );

        agregarCampo(
                pnlInformacion, gbc,
                "Hora:", txtHora, 2, 1
        );

        // FILA 3

        agregarCampo(
                pnlInformacion, gbc,
                "Monto:", txtMonto, 0, 2
        );

        // TABLA DE MOVIMIENTOS

        String[] columnas = {
            "Sec.",
            "Cuenta catálogo",
            "Descripción",
            "Débito",
            "Crédito"
        };

        Object[][] datos = {
            
        };

        JTable tablaDetalle = crearTabla(columnas, datos);

        JScrollPane scrollDetalle = new JScrollPane(tablaDetalle);

        scrollDetalle.setPreferredSize(
                new Dimension(600, 150)
        );

        scrollDetalle.setBorder(
                BorderFactory.createLineBorder(BORDE)
        );

        // PANEL CENTRAL

        JPanel pnlContenido = new JPanel(
                new BorderLayout(0, 10)
        );

        pnlContenido.setBackground(BLANCO);

        pnlContenido.add(
                pnlInformacion,
                BorderLayout.NORTH
        );

        pnlContenido.add(
                scrollDetalle,
                BorderLayout.CENTER
        );

        panel.add(pnlContenido, BorderLayout.CENTER);

        // TOTALES

        JPanel pnlTotalesDetalle = new JPanel(
                new GridLayout(1, 3, 10, 0)
        );

        pnlTotalesDetalle.setBackground(BLANCO);

        pnlTotalesDetalle.add(
                crearIndicador("Total Débito", "$12,450.00")
        );

        pnlTotalesDetalle.add(
                crearIndicador("Total Crédito", "$12,450.00")
        );

        pnlTotalesDetalle.add(
                crearIndicador("Diferencia", "$0.00")
        );

        panel.add(
                pnlTotalesDetalle,
                BorderLayout.SOUTH
        );

        panel.setPreferredSize(
                new Dimension(600, 370)
        );

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 400)
        );

        return panel;
    }

    // =====================================================
    // CONTENEDOR GENERAL PARA SECCIONES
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
    // TÍTULOS DE LAS SECCIONES
    // =====================================================

    private JLabel crearTitulo(String texto) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(
                new Font("SansSerif", Font.BOLD, 19)
        );

        etiqueta.setForeground(MORADO);

        return etiqueta;
    }
}
