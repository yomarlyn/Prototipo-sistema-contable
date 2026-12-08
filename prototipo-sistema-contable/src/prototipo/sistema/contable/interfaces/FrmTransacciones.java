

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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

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

    private JPanel pnlRegistro;

    // =====================================================
    // CAMPOS DE LA CABECERA
    // =====================================================

    private JTextField txtNumeroDoc;
    private JComboBox<String> cmbTipoDoc;
    private JTextField txtDescripcion;
    private JTextField txtFecha;
    private JTextField txtHora;
    private JTextField txtMonto;
    private JLabel lblEstadoDocumento;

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
        configurarValidacionDocumento();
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

    JPanel pnlPrincipal = new JPanel(new BorderLayout());
    pnlPrincipal.setBackground(FONDO);

    pnlRegistro = crearPanelRegistro();

    pnlPrincipal.add(pnlRegistro, BorderLayout.CENTER);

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
    // PANEL DERECHO: REGISTRO DE TRANSACCIÓN
    // =====================================================

  
private JPanel crearPanelRegistro() {

    JPanel panel = new JPanel(new BorderLayout(0, 12));
    panel.setBackground(FONDO);
    panel.setBorder(new EmptyBorder(10, 5, 10, 5));

    // TÍTULO
    JLabel lblTitulo = crearTitulo("Registro de Transacción");
    lblTitulo.setBorder(new EmptyBorder(0, 0, 5, 0));

    panel.add(lblTitulo, BorderLayout.NORTH);

    // CONTENEDOR GENERAL DEL FORMULARIO
    JPanel pnlFormulario = crearContenedor();
    pnlFormulario.setLayout(new BorderLayout(0, 12));
    pnlFormulario.setBorder(new EmptyBorder(12, 12, 12, 12));

    // DATOS GENERALES DEL DOCUMENTO
    JPanel pnlDatos = crearFormularioDocumento();
    pnlDatos.setBorder(new EmptyBorder(5, 5, 12, 5));

    pnlFormulario.add(pnlDatos, BorderLayout.NORTH);

    // MOVIMIENTOS DE LA TRANSACCIÓN
    JPanel pnlMovimientos = crearPanelMovimientos();

    pnlFormulario.add(pnlMovimientos, BorderLayout.CENTER);

    panel.add(pnlFormulario, BorderLayout.CENTER);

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
        
        // Etiqueta para indicar el estado del número de documento.
        lblEstadoDocumento = crearEtiqueta("");

        lblEstadoDocumento.setForeground(new Color(140, 90, 120));

        lblEstadoDocumento.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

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
        // Mostrar el estado del documento debajo de los campos.
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        gbc.weightx = 1;
        panel.add(lblEstadoDocumento, gbc);

        return panel;
    }

    // =====================================================
    // PANEL PARA AGREGAR MOVIMIENTOS
    // =====================================================

    private JPanel crearPanelMovimientos() {

        JPanel panel = new JPanel(new BorderLayout(10, 12));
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
        
        // Permitir que la tabla aproveche el espacio disponible.
        scrollTabla.setPreferredSize(new Dimension(900, 280));
        scrollTabla.setMinimumSize(new Dimension(400, 160));

        tablaMovimientos.setFillsViewportHeight(true);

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
// VALIDAR EL NÚMERO DE DOCUMENTO EN TIEMPO REAL
// =====================================================

private void configurarValidacionDocumento() {

    txtNumeroDoc.getDocument().addDocumentListener(
            new DocumentListener() {

        @Override
        public void insertUpdate(DocumentEvent e) {
            validarNumeroDocumento();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            validarNumeroDocumento();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            validarNumeroDocumento();
        }
    });
}

     // =====================================================
    // VALIDAR DATOS ANTES DE AGREGAR
    // =====================================================
  
private boolean validarDatosGenerales() {

    String numeroDocumento = txtNumeroDoc.getText().trim();

    String tipoDocumento = cmbTipoDoc.getSelectedItem() == null
            ? ""
            : cmbTipoDoc.getSelectedItem().toString().trim();

    String descripcion = txtDescripcion.getText().trim();

    // Validar número de documento.
    if (numeroDocumento.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Introduzca el número del documento."
        );
        txtNumeroDoc.requestFocus();
        return false;
    }

    // Validar tipo de documento.
    if (tipoDocumento.isEmpty()
            || tipoDocumento.equals("Seleccione tipo de documento")) {
        JOptionPane.showMessageDialog(
                this,
                "Seleccione el tipo de documento."
        );
        cmbTipoDoc.requestFocus();
        return false;
    }

    // Validar descripción.
    if (descripcion.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Introduzca una descripción para la transacción."
        );
        txtDescripcion.requestFocus();
        return false;
    }

    // Evitar el separador que se utiliza en los archivos TXT.
    if (numeroDocumento.contains(";")
            || tipoDocumento.contains(";")
            || descripcion.contains(";")) {

        JOptionPane.showMessageDialog(
                this,
                "Error: los campos no pueden contener punto y coma (;).",
                "Caracteres no permitidos",
                JOptionPane.WARNING_MESSAGE
        );
        return false;
    }

    // Verificar que el documento no esté registrado.
    try {
        ArchivoTransacciones archivo = new ArchivoTransacciones();

        if (archivo.buscarCabecera(numeroDocumento) != null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Este número de documento ya está registrado."
            );
            txtNumeroDoc.requestFocus();
            return false;
        }

    } catch (IOException e) {
        JOptionPane.showMessageDialog(
                this,
                "No se pudo verificar el documento:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
        return false;
    }

    return true;
}

// =====================================================
// COMPROBAR SI EL DOCUMENTO YA ESTÁ REGISTRADO
// =====================================================

private void validarNumeroDocumento() {

    String numero = txtNumeroDoc.getText().trim();

    if (numero.isEmpty()) {
        lblEstadoDocumento.setText("");
        return;
    }

    try {

        ArchivoTransacciones archivo = new ArchivoTransacciones();

        CabeceraTransaccion existente =
                archivo.buscarCabecera(numero);

        if (existente == null) {

            lblEstadoDocumento.setText("Creando");

            lblEstadoDocumento.setForeground(
                    new Color(140, 90, 120)
            );

        } else {

            lblEstadoDocumento.setText(
                    "Este documento ya está registrado."
            );

            lblEstadoDocumento.setForeground(Color.RED);
        }

    } catch (IOException e) {

        lblEstadoDocumento.setText(
                "No se pudo verificar el documento."
        );

        lblEstadoDocumento.setForeground(Color.RED);
    }
}
    
    // =====================================================
    // AGREGAR UN DETALLE A LA TRANSACCIÓN
    // =====================================================

    private void agregarDetalle() {
        
        if (!validarDatosGenerales()) {
        return;
        }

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
        
        // Comprobar que el documento todavía no esté registrado.
try {

    ArchivoTransacciones archivo = new ArchivoTransacciones();

    if (archivo.buscarCabecera(numeroDocumento) != null) {

        JOptionPane.showMessageDialog(
                this,
                "Este número de documento ya está registrado.",
                "Documento existente",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

} catch (IOException e) {

    JOptionPane.showMessageDialog(
            this,
            "No se pudo verificar el documento: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
    );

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

       // Validar que los importes no sean negativos.
if (debito < 0 || credito < 0) {
    JOptionPane.showMessageDialog(
            this,
            "Error: la cantidad no puede ser negativa.",
            "Cantidad inválida",
            JOptionPane.WARNING_MESSAGE
    );
    return;
}

// Validar que al menos uno de los campos tenga una cantidad.
if (debito == 0 && credito == 0) {
    JOptionPane.showMessageDialog(
            this,
            "Introduzca una cantidad en débito o crédito.",
            "Cantidad requerida",
            JOptionPane.WARNING_MESSAGE
    );
    return;
}

// No permitir cantidades en ambos campos simultáneamente.
if (debito > 0 && credito > 0) {
    JOptionPane.showMessageDialog(
            this,
            "Introduzca un valor en débito o crédito, pero no en ambos.",
            "Movimiento inválido",
            JOptionPane.WARNING_MESSAGE
    );
    return;
}

        String comentario = txtComentario.getText().trim();
        // No permitir el separador utilizado en los archivos TXT.
if (comentario.contains(";")
        || comentario.contains("\n")
        || comentario.contains("\r")) {

    JOptionPane.showMessageDialog(
            this,
            "El comentario no puede contener punto y coma (;) ni saltos de línea.",
            "Comentario inválido",
            JOptionPane.WARNING_MESSAGE
    );

    txtComentario.requestFocus();
    return;
}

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

        // Validar los datos generales de la transacción.
        if (!validarDatosGenerales()) {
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
