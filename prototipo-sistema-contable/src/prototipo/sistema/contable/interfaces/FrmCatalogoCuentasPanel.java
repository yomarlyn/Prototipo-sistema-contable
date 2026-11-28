package prototipo.sistema.contable.interfaces;   // <- ajusta si tu paquete es otro

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

/**
 * Mantenimiento de Catálogo de Cuentas - Sistema CONSULT.
 * Solo diseño visual: sin funcionalidad, conexiones ni validaciones.
 * Toda la interfaz se construye por código (sin GUI Builder).
 */
public class FrmCatalogoCuentasPanel extends JPanel {

    //paletas y fuentes
    private static final Color COLOR_FONDO        = new Color(245, 241, 234);
    private static final Color COLOR_MORADO       = new Color(89, 51, 75);
    private static final Color COLOR_BOTON        = new Color(140, 90, 120);
    private static final Color COLOR_TEXTO        = new Color(40, 30, 35);
    private static final Color COLOR_BORDE        = new Color(200, 190, 180);
    private static final Color COLOR_TARJETA      = new Color(255, 252, 247);
    private static final Color COLOR_SOLO_LECTURA = new Color(232, 228, 230);
    private static final Color COLOR_SELECCION    = new Color(214, 190, 210);

    private static final Font FUENTE         = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 13);
    
       // ===================== Catálogo de cuentas inicial =====================
    // Cada fila: {Nro_Cta, Descripcion_Cta, Tipo_Cta, Nivel_Cta, Cta_Padre}
    // Cta_Padre = 0 significa "sin cuenta padre". El primer dígito del Nro_Cta es el grupo.
    private static final Object[][] CATALOGO_BASE = {
            {1, "Activo", "General", 1, 0},
            {11, "Activo Corriente", "General", 2, 1},
            {1101, "Caja General", "Detalle", 3, 11},
            {1102, "Caja Chica", "Detalle", 3, 11},
            {1103, "Bancos - Cuenta Corriente", "Detalle", 3, 11},
            {1104, "Bancos - Cuenta de Ahorros", "Detalle", 3, 11},
            {1105, "Cuentas por Cobrar Clientes", "Detalle", 3, 11},
            {1106, "Documentos por Cobrar", "Detalle", 3, 11},
            {1107, "Anticipos a Proveedores", "Detalle", 3, 11},
            {1108, "Préstamos a Empleados", "Detalle", 3, 11},
            {1109, "ITBIS Adelantado", "Detalle", 3, 11},
            {1110, "Anticipos de ISR", "Detalle", 3, 11},
            {1111, "Inventario de Mercancías", "Detalle", 3, 11},
            {1112, "Gastos Pagados por Anticipado", "Detalle", 3, 11},
            {1113, "Provisión para Cuentas Incobrables (-)", "Detalle", 3, 11},
            {12, "Activo No Corriente", "General", 2, 1},
            {1201, "Terrenos", "Detalle", 3, 12},
            {1202, "Edificios", "Detalle", 3, 12},
            {1203, "Mobiliario y Equipo de Oficina", "Detalle", 3, 12},
            {1204, "Equipo de Computación", "Detalle", 3, 12},
            {1205, "Vehículos", "Detalle", 3, 12},
            {1206, "Depreciación Acumulada - Edificios (-)", "Detalle", 3, 12},
            {1207, "Depreciación Acumulada - Mobiliario y Equipo (-)", "Detalle", 3, 12},
            {1208, "Depreciación Acumulada - Equipo de Computación (-)", "Detalle", 3, 12},
            {1209, "Depreciación Acumulada - Vehículos (-)", "Detalle", 3, 12},
            {1210, "Depósitos en Garantía", "Detalle", 3, 12},
            {1211, "Software y Licencias", "Detalle", 3, 12},
            {1212, "Amortización Acumulada (-)", "Detalle", 3, 12},
            {2, "Pasivo", "General", 1, 0},
            {21, "Pasivo Corriente", "General", 2, 2},
            {2101, "Cuentas por Pagar Proveedores", "Detalle", 3, 21},
            {2102, "Documentos por Pagar", "Detalle", 3, 21},
            {2103, "Préstamos Bancarios a Corto Plazo", "Detalle", 3, 21},
            {2104, "ITBIS por Pagar", "Detalle", 3, 21},
            {2105, "ISR por Pagar", "Detalle", 3, 21},
            {2106, "Retenciones de ISR por Pagar", "Detalle", 3, 21},
            {2107, "Sueldos por Pagar", "Detalle", 3, 21},
            {2108, "Retenciones a Empleados (TSS) por Pagar", "Detalle", 3, 21},
            {2109, "Aportes Patronales por Pagar", "Detalle", 3, 21},
            {2110, "Regalía Pascual por Pagar", "Detalle", 3, 21},
            {2111, "Vacaciones por Pagar", "Detalle", 3, 21},
            {2112, "Anticipos de Clientes", "Detalle", 3, 21},
            {2113, "Gastos Acumulados por Pagar", "Detalle", 3, 21},
            {2114, "Intereses por Pagar", "Detalle", 3, 21},
            {22, "Pasivo No Corriente", "General", 2, 2},
            {2201, "Préstamos Bancarios a Largo Plazo", "Detalle", 3, 22},
            {2202, "Hipotecas por Pagar", "Detalle", 3, 22},
            {2203, "Documentos por Pagar a Largo Plazo", "Detalle", 3, 22},
            {2204, "Provisión para Prestaciones Laborales", "Detalle", 3, 22},
            {3, "Capital", "General", 1, 0},
            {31, "Capital Social", "General", 2, 3},
            {3101, "Capital Suscrito y Pagado", "Detalle", 3, 31},
            {3102, "Aportes para Futuras Capitalizaciones", "Detalle", 3, 31},
            {32, "Reservas", "General", 2, 3},
            {3201, "Reserva Legal", "Detalle", 3, 32},
            {33, "Resultados", "General", 2, 3},
            {3301, "Utilidades Retenidas", "Detalle", 3, 33},
            {3302, "Utilidad o Pérdida del Ejercicio", "Detalle", 3, 33},
            {3303, "Retiros del Propietario / Dividendos", "Detalle", 3, 33},
            {4, "Ingresos", "General", 1, 0},
            {41, "Ingresos Operacionales", "General", 2, 4},
            {4101, "Ventas de Mercancías", "Detalle", 3, 41},
            {4102, "Ingresos por Servicios", "Detalle", 3, 41},
            {4103, "Devoluciones y Descuentos en Ventas (-)", "Detalle", 3, 41},
            {42, "Otros Ingresos", "General", 2, 4},
            {4201, "Intereses Ganados", "Detalle", 3, 42},
            {4202, "Ingresos por Alquileres", "Detalle", 3, 42},
            {4203, "Ganancia en Venta de Activos", "Detalle", 3, 42},
            {4204, "Diferencia Cambiaria Ganada", "Detalle", 3, 42},
            {4205, "Otros Ingresos", "Detalle", 3, 42},
            {5, "Costos", "General", 1, 0},
            {51, "Costo de Ventas", "General", 2, 5},
            {5101, "Costo de Mercancías Vendidas", "Detalle", 3, 51},
            {5102, "Compras", "Detalle", 3, 51},
            {5103, "Devoluciones y Descuentos en Compras (-)", "Detalle", 3, 51},
            {5104, "Fletes sobre Compras", "Detalle", 3, 51},
            {5105, "Costo de Servicios Prestados", "Detalle", 3, 51},
            {6, "Gastos", "General", 1, 0},
            {61, "Gastos de Personal", "General", 2, 6},
            {6101, "Sueldos y Salarios", "Detalle", 3, 61},
            {6102, "Horas Extras", "Detalle", 3, 61},
            {6103, "Comisiones al Personal", "Detalle", 3, 61},
            {6104, "Bonificaciones", "Detalle", 3, 61},
            {6105, "Regalía Pascual", "Detalle", 3, 61},
            {6106, "Vacaciones", "Detalle", 3, 61},
            {6107, "Aportes Patronales (TSS)", "Detalle", 3, 61},
            {6108, "INFOTEP", "Detalle", 3, 61},
            {6109, "Prestaciones Laborales", "Detalle", 3, 61},
            {62, "Gastos Administrativos", "General", 2, 6},
            {6201, "Alquiler", "Detalle", 3, 62},
            {6202, "Energía Eléctrica", "Detalle", 3, 62},
            {6203, "Agua, Teléfono e Internet", "Detalle", 3, 62},
            {6204, "Papelería y Útiles de Oficina", "Detalle", 3, 62},
            {6205, "Mantenimiento y Reparaciones", "Detalle", 3, 62},
            {6206, "Honorarios Profesionales", "Detalle", 3, 62},
            {6207, "Seguros", "Detalle", 3, 62},
            {6208, "Impuestos, Patentes y Tasas", "Detalle", 3, 62},
            {6209, "Depreciación", "Detalle", 3, 62},
            {6210, "Amortización", "Detalle", 3, 62},
            {6211, "Cuentas Incobrables", "Detalle", 3, 62},
            {63, "Gastos de Ventas", "General", 2, 6},
            {6301, "Publicidad y Propaganda", "Detalle", 3, 63},
            {6302, "Comisiones sobre Ventas", "Detalle", 3, 63},
            {6303, "Transporte y Combustible", "Detalle", 3, 63},
            {6304, "Gastos de Representación", "Detalle", 3, 63},
            {64, "Gastos Financieros", "General", 2, 6},
            {6401, "Intereses Bancarios", "Detalle", 3, 64},
            {6402, "Comisiones y Cargos Bancarios", "Detalle", 3, 64},
            {6403, "Diferencia Cambiaria Perdida", "Detalle", 3, 64},
            {6404, "Pérdida en Venta de Activos", "Detalle", 3, 64},
            {65, "Impuesto sobre la Renta", "General", 2, 6},
            {6501, "Gasto de Impuesto sobre la Renta", "Detalle", 3, 65}
    };

    private static final String[] GRUPOS = {
            "Activo", "Pasivo", "Capital", "Ingresos", "Costos", "Gastos"};

    //paneles
    private JPanel pnlEncabezado;
    private JPanel pnlContenido;
    private JPanel pnlSuperior;
    private JPanel pnlDatosCuenta;
    private JPanel pnlCampos;
    private JPanel pnlGrupoCuenta;
    private JPanel pnlRadios;
    private JPanel pnlCentro;
    private JPanel pnlBusqueda;
    private JPanel pnlTabla;
    private JPanel pnlBotones;
    private JPanel pnlBotonesAccion;
    private JPanel pnlFecha;
    private JPanel pnlHora;

    // ===================== Etiquetas =====================
    private JLabel lblTituloCatalogo;
    private JLabel lblTituloDatos;
    private JLabel lblTituloGrupo;
    private JLabel lblBuscar;

    // ===================== Campos del formulario =====================
    private JTextField txtNumeroCuenta;
    private JTextField txtDescripcion;
    private JComboBox<String> cmbTipoCuenta;
    private JTextField txtNivelCuenta;
    private JComboBox<String> cmbCuentaPadre;
    private JComboBox<String> cmbGrupoCuenta;
    private JTextField txtFechaCreacion;
    private JTextField txtHoraCreacion;
    private JTextField txtDebitoAcum;
    private JTextField txtCreditoAcum;
    private JTextField txtBalanceCuenta;

    // ===================== Tipo de cuenta (grupo) =====================
    private JRadioButton rdoActivo;
    private JRadioButton rdoPasivo;
    private JRadioButton rdoCapital;
    private JRadioButton rdoIngresos;
    private JRadioButton rdoCostos;
    private JRadioButton rdoGastos;
    private ButtonGroup grpGrupoCuenta;

    // ===================== Búsqueda =====================
    private JTextField txtBuscar;
    private JButton btnBuscar;

    // ===================== Tabla =====================
    private JTable tblCatalogoCuentas;
    private DefaultTableModel modeloCatalogo;
    private TableRowSorter<DefaultTableModel> sorterCatalogo;
    private JScrollPane scrCatalogo;

    // ===================== Botones =====================
    private JButton btnCrear;
    private JButton btnModificar;
    private JButton btnDesactivar;
    private JButton btnLimpiar;
    private JButton btnSalir;
    private Runnable accionSalir;

    // ===================== Constructor =====================
    public FrmCatalogoCuentasPanel() {
        super(new BorderLayout());
        setBackground(COLOR_FONDO);
        construirEncabezado();
        construirContenido();
        
        
    }// fin constructor
    
    public void setAccionSalir(Runnable accionSalir) {
        this.accionSalir = accionSalir;
    }

    //  ENCABEZADO
    private void construirEncabezado() {
        pnlEncabezado = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        pnlEncabezado.setBackground(COLOR_MORADO);
        pnlEncabezado.setPreferredSize(new Dimension(0, 70));

        lblTituloCatalogo = new JLabel("Mantenimiento de Catálogo de Cuentas",
                crearIcono("libro", 34, Color.WHITE), SwingConstants.LEFT);
        lblTituloCatalogo.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTituloCatalogo.setForeground(Color.WHITE);
        lblTituloCatalogo.setIconTextGap(14);

        pnlEncabezado.add(lblTituloCatalogo);
        add(pnlEncabezado, BorderLayout.NORTH);
    }

    //  CONTENIDO PRINCIPAL
    private void construirContenido() {
        pnlContenido = new JPanel(new BorderLayout(0, 12));
        pnlContenido.setBackground(COLOR_FONDO);
        pnlContenido.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // --- Zona superior: datos + tipo de cuenta ---
        pnlSuperior = new JPanel(new BorderLayout(15, 0));
        pnlSuperior.setOpaque(false);
        construirDatosCuenta();
        construirGrupoCuenta();
        pnlSuperior.add(pnlDatosCuenta, BorderLayout.CENTER);
        pnlSuperior.add(pnlGrupoCuenta, BorderLayout.EAST);

        // --- Zona central: búsqueda + tabla ---
        pnlCentro = new JPanel(new BorderLayout(0, 10));
        pnlCentro.setOpaque(false);
        construirBusqueda();
        construirTabla();
        pnlCentro.add(pnlBusqueda, BorderLayout.NORTH);
        pnlCentro.add(pnlTabla, BorderLayout.CENTER);

        // --- Zona inferior: botones ---
        construirBotones();

        pnlContenido.add(pnlSuperior, BorderLayout.NORTH);
        pnlContenido.add(pnlCentro, BorderLayout.CENTER);
        pnlContenido.add(pnlBotones, BorderLayout.SOUTH);
        add(pnlContenido, BorderLayout.CENTER);
    }

    //  SECCIÓN: DATOS DE LA CUENTA
    
    private void construirDatosCuenta() {
        pnlDatosCuenta = new JPanel(new BorderLayout());
        pnlDatosCuenta.setBackground(COLOR_TARJETA);
        pnlDatosCuenta.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));

        lblTituloDatos = crearTitulo("Datos de la Cuenta");

        pnlCampos = new JPanel(new GridBagLayout());
        pnlCampos.setOpaque(false);
        pnlCampos.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // ----- Creación de componentes -----
        txtNumeroCuenta = crearCampoTexto("Ej. 101");
        txtDescripcion  = crearCampoTexto("Ej. Caja General");

        cmbTipoCuenta = new JComboBox<>(new String[]{"General", "Detalle"});
        estilizarCombo(cmbTipoCuenta);

        txtNivelCuenta = crearCampoTexto(null);
        txtNivelCuenta.setText("1");
        txtNivelCuenta.setColumns(5);

        cmbCuentaPadre = new JComboBox<>(new String[]{
                "Seleccione una cuenta...", "1 - Activo", "11 - Activo Corriente",
                "2 - Pasivo", "4 - Ingresos"});
        estilizarCombo(cmbCuentaPadre);

        cmbGrupoCuenta = new JComboBox<>(new String[]{
                "Activo", "Pasivo", "Capital", "Ingresos", "Costos", "Gastos"});
        estilizarCombo(cmbGrupoCuenta);

        txtFechaCreacion = crearCampoTexto(null);
        txtFechaCreacion.setText("28/11/2026");
        txtFechaCreacion.setEditable(false);
        txtFechaCreacion.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        pnlFecha = crearCampoConIcono(txtFechaCreacion, "calendario");

        txtHoraCreacion = crearCampoTexto(null);
        txtHoraCreacion.setText("05:30 PM");
        txtHoraCreacion.setEditable(false);
        txtHoraCreacion.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        pnlHora = crearCampoConIcono(txtHoraCreacion, "reloj");

        txtDebitoAcum    = crearCampoInformativo();
        txtCreditoAcum   = crearCampoInformativo();
        txtBalanceCuenta = crearCampoInformativo();

        // ----- Primera columna (x = 0 etiqueta, x = 1 campo) -----
        agregar(pnlCampos, crearEtiqueta("Nro. Cta. *:"), 0, 0, false);
        agregar(pnlCampos, txtNumeroCuenta, 1, 0, true);
        agregar(pnlCampos, crearEtiqueta("Descripción Cta. *:"), 0, 1, false);
        agregar(pnlCampos, txtDescripcion, 1, 1, true);
        agregar(pnlCampos, crearEtiqueta("Tipo_Cta (Gral o Det) *:"), 0, 2, false);
        agregar(pnlCampos, cmbTipoCuenta, 1, 2, true);
        agregar(pnlCampos, crearEtiqueta("Nivel_Cta *:"), 0, 3, false);
        agregar(pnlCampos, txtNivelCuenta, 1, 3, false);

        // ----- Segunda columna (x = 2 etiqueta, x = 3 campo) -----
        agregar(pnlCampos, crearEtiqueta("Cta_Padre *:"), 2, 0, false);
        agregar(pnlCampos, cmbCuentaPadre, 3, 0, true);
        agregar(pnlCampos, crearEtiqueta("Grupo_Cta *:"), 2, 1, false);
        agregar(pnlCampos, cmbGrupoCuenta, 3, 1, true);
        agregar(pnlCampos, crearEtiqueta("Fecha_Creacion_Cta *:"), 2, 2, false);
        agregar(pnlCampos, pnlFecha, 3, 2, true);
        agregar(pnlCampos, crearEtiqueta("Hora_Creacion_Cta *:"), 2, 3, false);
        agregar(pnlCampos, pnlHora, 3, 3, true);
        agregar(pnlCampos, crearEtiqueta("Debito_Acum_Cta:"), 2, 4, false);
        agregar(pnlCampos, txtDebitoAcum, 3, 4, true);
        agregar(pnlCampos, crearEtiqueta("Credito_Acum_Cta:"), 2, 5, false);
        agregar(pnlCampos, txtCreditoAcum, 3, 5, true);
        agregar(pnlCampos, crearEtiqueta("Balance_Cta:"), 2, 6, false);
        agregar(pnlCampos, txtBalanceCuenta, 3, 6, true);

        pnlDatosCuenta.add(lblTituloDatos, BorderLayout.NORTH);
        pnlDatosCuenta.add(pnlCampos, BorderLayout.CENTER);
    }

    // =====================================================================
    //  SECCIÓN: TIPO DE CUENTA (GRUPO)
    // =====================================================================
    private void construirGrupoCuenta() {
        pnlGrupoCuenta = new JPanel(new BorderLayout());
        pnlGrupoCuenta.setBackground(COLOR_TARJETA);
        pnlGrupoCuenta.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        pnlGrupoCuenta.setPreferredSize(new Dimension(210, 0));

        lblTituloGrupo = crearTitulo("Tipo de Cuenta");

        pnlRadios = new JPanel(new GridLayout(6, 1, 0, 4));
        pnlRadios.setOpaque(false);
        pnlRadios.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));

        rdoActivo   = crearRadio("Activo");
        rdoPasivo   = crearRadio("Pasivo");
        rdoCapital  = crearRadio("Capital");
        rdoIngresos = crearRadio("Ingresos");
        rdoCostos   = crearRadio("Costos");
        rdoGastos   = crearRadio("Gastos");

        grpGrupoCuenta = new ButtonGroup();
        JRadioButton[] radios = {rdoActivo, rdoPasivo, rdoCapital, rdoIngresos, rdoCostos, rdoGastos};
        for (JRadioButton r : radios) {
            grpGrupoCuenta.add(r);
            pnlRadios.add(r);
            // Solo visual: resalta en morado la opción seleccionada
            r.addItemListener(e -> r.setForeground(r.isSelected() ? COLOR_MORADO : COLOR_TEXTO));
        }
        rdoActivo.setSelected(true);

        pnlGrupoCuenta.add(lblTituloGrupo, BorderLayout.NORTH);
        pnlGrupoCuenta.add(pnlRadios, BorderLayout.CENTER);
    }

    // =====================================================================
    //  SECCIÓN: BÚSQUEDA
    // =====================================================================
     private void construirBusqueda() {
        pnlBusqueda = new JPanel(new BorderLayout(10, 0));
        pnlBusqueda.setBackground(COLOR_TARJETA);
        pnlBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(8, 12, 8, 8)));

        lblBuscar = new JLabel("Buscar Cuenta:", crearIcono("lupa", 22, COLOR_MORADO), SwingConstants.LEFT);
        lblBuscar.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblBuscar.setForeground(COLOR_TEXTO);
        lblBuscar.setIconTextGap(10);

        txtBuscar = crearCampoTexto("Escriba el número o la descripción de la cuenta...");

        btnBuscar = new JButton();
        estilizarBoton(btnBuscar, "lupa", 70, 34);

        pnlBusqueda.add(lblBuscar, BorderLayout.WEST);
        pnlBusqueda.add(txtBuscar, BorderLayout.CENTER);
        pnlBusqueda.add(btnBuscar, BorderLayout.EAST);
    }

      // =====================================================================
    //  SECCIÓN: TABLA DEL CATÁLOGO
    // =====================================================================
    private void construirTabla() {
        pnlTabla = new JPanel(new BorderLayout());
        pnlTabla.setOpaque(false);

        String[] columnas = {
                "Nro. de Cuenta", "Descripción", "Tipo de Cuenta", "Nivel", "Cuenta Padre",
                "Grupo Contable", "Fecha de Creación", "Hora de Creación",
                "Débito Acumulado", "Crédito Acumulado", "Balance", "Estado"
        };
        // Las filas se generan a partir del catálogo inicial (CATALOGO_BASE)
        Object[][] datos = new Object[CATALOGO_BASE.length][12];
        for (int i = 0; i < CATALOGO_BASE.length; i++) {
            Object[] c = CATALOGO_BASE[i];
            int nro = (Integer) c[0];
            int padre = (Integer) c[4];
            String grupo = GRUPOS[Integer.parseInt(String.valueOf(nro).substring(0, 1)) - 1];
            datos[i] = new Object[]{
                    nro, c[1], c[2], c[3], padre == 0 ? "-" : (Object) padre, grupo,
                    "28/11/2026", "08:00 AM", "0.00", "0.00", "0.00", "Habilitado"
            };
        }

        modeloCatalogo = new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tblCatalogoCuentas = new JTable(modeloCatalogo);
        tblCatalogoCuentas.setFont(FUENTE);
        tblCatalogoCuentas.setForeground(COLOR_TEXTO);
        tblCatalogoCuentas.setBackground(Color.WHITE);
        tblCatalogoCuentas.setRowHeight(28);
        tblCatalogoCuentas.setGridColor(new Color(225, 218, 208));
        tblCatalogoCuentas.setShowHorizontalLines(true);
        tblCatalogoCuentas.setShowVerticalLines(true);
        tblCatalogoCuentas.setSelectionBackground(COLOR_SELECCION);
        tblCatalogoCuentas.setSelectionForeground(COLOR_TEXTO);
        tblCatalogoCuentas.setFillsViewportHeight(true);
        tblCatalogoCuentas.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // activa el scroll horizontal

        // Encabezado morado con letras blancas
        JTableHeader header = tblCatalogoCuentas.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(COLOR_MORADO);
                setForeground(Color.WHITE);
                setFont(FUENTE_NEGRITA);
                setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(120, 80, 105)));
                return this;
            }
        });

        // Alineación: centradas y a la derecha
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        int[] centradas = {0, 2, 3, 4, 5, 6, 7};
        int[] alineadasDerecha = {8, 9, 10};
        for (int c : centradas) {
            tblCatalogoCuentas.getColumnModel().getColumn(c).setCellRenderer(centro);
        }
        for (int c : alineadasDerecha) {
            tblCatalogoCuentas.getColumnModel().getColumn(c).setCellRenderer(derecha);
        }

        // Estado: verde (Habilitado) o rojo suave (Deshabilitado)
        tblCatalogoCuentas.getColumnModel().getColumn(11).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setHorizontalAlignment(CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setOpaque(true);
                if ("Habilitado".equals(v)) {
                    lbl.setBackground(new Color(214, 237, 208));
                    lbl.setForeground(new Color(46, 110, 40));
                } else {
                    lbl.setBackground(new Color(240, 214, 214));
                    lbl.setForeground(new Color(150, 45, 45));
                }
                return lbl;
            }
        });

        // Anchos de columna
        int[] anchos = {90, 220, 90, 80, 90, 100, 110, 100, 130, 130, 110, 120};
        for (int i = 0; i < anchos.length; i++) {
            tblCatalogoCuentas.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        
        // Búsqueda en vivo: filtra mientras se escribe en txtBuscar
        sorterCatalogo = new TableRowSorter<>(modeloCatalogo);
        tblCatalogoCuentas.setRowSorter(sorterCatalogo);

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarCuentas();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarCuentas();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarCuentas();
            }
        });

        btnBuscar.addActionListener(e -> filtrarCuentas());

        
        // Fila de ejemplo seleccionada, solo para apreciar el estilo
        tblCatalogoCuentas.setRowSelectionInterval(0, 0);

        scrCatalogo = new JScrollPane(tblCatalogoCuentas,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrCatalogo.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        scrCatalogo.getViewport().setBackground(COLOR_TARJETA);

        pnlTabla.add(scrCatalogo, BorderLayout.CENTER);
    }

    // =====================================================================
    //  SECCIÓN: BOTONES DE ACCIÓN
    // =====================================================================
    private void construirBotones() {
        pnlBotones = new JPanel(new BorderLayout());
        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        pnlBotonesAccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlBotonesAccion.setOpaque(false);

        btnCrear      = new JButton("Crear");
        btnModificar  = new JButton("Modificar");
        btnDesactivar = new JButton("Desactivar");
        btnLimpiar    = new JButton("Limpiar");
        btnSalir      = new JButton("Salir");

        estilizarBoton(btnCrear,      "mas",        170, 50);
        estilizarBoton(btnModificar,  "lapiz",      170, 50);
        estilizarBoton(btnDesactivar, "desactivar", 170, 50);
        estilizarBoton(btnLimpiar,    "limpiar",    170, 50);
        estilizarBoton(btnSalir,      "salir",      150, 50);

        btnSalir.addActionListener(e -> {
            if (accionSalir != null) {
                accionSalir.run();
            }
        });
        
        pnlBotonesAccion.add(btnCrear);
        pnlBotonesAccion.add(btnModificar);
        pnlBotonesAccion.add(btnDesactivar);
        pnlBotonesAccion.add(btnLimpiar);

        pnlBotones.add(pnlBotonesAccion, BorderLayout.WEST);
        pnlBotones.add(btnSalir, BorderLayout.EAST);
    }

    //  MÉTODOS AUXILIARES DE ESTILO

    
    /** Filtra la tabla por Nro. Cta. (col. 0) o Descripción Cta. (col. 1). */
    private void filtrarCuentas() {
        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {
            sorterCatalogo.setRowFilter(null);
        } else {
            sorterCatalogo.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(texto), 0, 1));
        }
    }

    /** Franja morada con texto blanco que va encima de cada tarjeta. */
    private JLabel crearTitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setOpaque(true);
        lbl.setBackground(COLOR_MORADO);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        lbl.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return lbl;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_NEGRITA);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    /** Campo de texto blanco con borde discreto y placeholder opcional. */
    private JTextField crearCampoTexto(final String placeholder) {
        JTextField txt = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (placeholder != null && getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(160, 150, 155));
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, getInsets().left, y);
                    g2.dispose();
                }
            }
        };
        txt.setFont(FUENTE);
        txt.setForeground(COLOR_TEXTO);
        txt.setBackground(Color.WHITE);
        txt.setBorder(crearBordeCampo());
        return txt;
    }

    /** Campo numérico de solo lectura con aspecto diferenciado (gris). */
    private JTextField crearCampoInformativo() {
        JTextField txt = crearCampoTexto(null);
        txt.setText("0.00");
        txt.setEditable(false);
        txt.setBackground(COLOR_SOLO_LECTURA);
        txt.setForeground(new Color(130, 120, 125));
        txt.setHorizontalAlignment(SwingConstants.RIGHT);
        return txt;
    }

    private Border crearBordeCampo() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    /** Campo (fecha u hora) con un icono a la derecha dentro del mismo recuadro. */
    private JPanel crearCampoConIcono(JTextField txt, String icono) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        txt.setBackground(Color.WHITE);
        txt.setForeground(COLOR_TEXTO);
        JLabel lbl = new JLabel(crearIcono(icono, 18, COLOR_MORADO));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 8));
        pnl.add(txt, BorderLayout.CENTER);
        pnl.add(lbl, BorderLayout.EAST);
        return pnl;
    }

    private void estilizarCombo(JComboBox<String> cmb) {
        cmb.setFont(FUENTE);
        cmb.setBackground(Color.WHITE);
        cmb.setForeground(COLOR_TEXTO);
    }

    private JRadioButton crearRadio(String texto) {
        JRadioButton rdo = new JRadioButton(texto);
        rdo.setFont(new Font("SansSerif", Font.PLAIN, 16));
        rdo.setForeground(COLOR_TEXTO);
        rdo.setOpaque(false);
        rdo.setFocusPainted(false);
        return rdo;
    }

    /** Botón mate de color COLOR_BOTON, texto blanco e icono. */
    private void estilizarBoton(JButton btn, String icono, int ancho, int alto) {
        btn.setUI(new BasicButtonUI());              // quita brillos del Look & Feel
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(COLOR_BOTON);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setIconTextGap(10);
        btn.setIcon(crearIcono(icono, 22, Color.WHITE));
        btn.setPreferredSize(new Dimension(ancho, alto));
    }

    /** Agrega un componente al GridBagLayout del formulario. */
    private void agregar(JPanel panel, Component comp, int x, int y, boolean estirar) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.ipady = 6;
        if (estirar) {
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
        }
        panel.add(comp, gbc);
    }

    // =====================================================================
    //  ICONOS DIBUJADOS POR CÓDIGO (no requieren archivos de imagen)
    // =====================================================================
    private ImageIcon crearIcono(String tipo, int t, Color color) {
        BufferedImage img = new BufferedImage(t, t, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(t / 24.0, t / 24.0);                 // se dibuja sobre una cuadrícula de 24x24
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (tipo) {
            case "libro": {
                Path2D.Double izq = new Path2D.Double();
                izq.moveTo(2, 5); izq.lineTo(11, 6.5); izq.lineTo(11, 20); izq.lineTo(2, 18.5);
                izq.closePath();
                Path2D.Double der = new Path2D.Double();
                der.moveTo(22, 5); der.lineTo(13, 6.5); der.lineTo(13, 20); der.lineTo(22, 18.5);
                der.closePath();
                g.draw(izq);
                g.draw(der);
                g.draw(new Line2D.Double(4.5, 9.5, 8.5, 10.2));
                g.draw(new Line2D.Double(4.5, 13, 8.5, 13.7));
                g.draw(new Line2D.Double(19.5, 9.5, 15.5, 10.2));
                g.draw(new Line2D.Double(19.5, 13, 15.5, 13.7));
                break;
            }
            case "mas": {
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(12, 4, 12, 20));
                g.draw(new Line2D.Double(4, 12, 20, 12));
                break;
            }
            case "lapiz": {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(4, 20); p.lineTo(5, 15); p.lineTo(16, 4); p.lineTo(20, 8);
                p.lineTo(9, 19); p.closePath();
                g.fill(p);
                break;
            }
            case "desactivar": {
                g.fill(new Ellipse2D.Double(3, 3, 18, 18));
                g.setComposite(AlphaComposite.Clear);
                g.fill(new Rectangle2D.Double(7, 10.8, 10, 2.4));
                break;
            }
            case "limpiar": {
                g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Arc2D.Double(4, 4, 16, 16, 60, 270, Arc2D.OPEN));
                Path2D.Double flecha = new Path2D.Double();
                flecha.moveTo(15, 15); flecha.lineTo(23, 15); flecha.lineTo(19, 21);
                flecha.closePath();
                g.fill(flecha);
                break;
            }
            case "salir": {
                Path2D.Double puerta = new Path2D.Double();
                puerta.moveTo(10, 4); puerta.lineTo(4, 4); puerta.lineTo(4, 20); puerta.lineTo(10, 20);
                g.draw(puerta);
                g.draw(new Line2D.Double(9, 12, 20, 12));
                g.draw(new Line2D.Double(16, 8, 20, 12));
                g.draw(new Line2D.Double(16, 16, 20, 12));
                break;
            }
            case "lupa": {
                g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g.draw(new Line2D.Double(14, 14, 20, 20));
                break;
            }
            case "calendario": {
                g.draw(new RoundRectangle2D.Double(4, 6, 16, 14, 3, 3));
                g.draw(new Line2D.Double(4, 10.5, 20, 10.5));
                g.draw(new Line2D.Double(8, 4, 8, 8));
                g.draw(new Line2D.Double(16, 4, 16, 8));
                g.fill(new Rectangle2D.Double(7, 13, 2.5, 2.5));
                g.fill(new Rectangle2D.Double(11, 13, 2.5, 2.5));
                g.fill(new Rectangle2D.Double(15, 13, 2.5, 2.5));
                break;
            }
            case "reloj": {
                g.draw(new Ellipse2D.Double(4, 4, 16, 16));
                g.draw(new Line2D.Double(12, 8, 12, 12));
                g.draw(new Line2D.Double(12, 12, 15, 14));
                break;
            }
            default:
                break;
        }
        g.dispose();
        return new ImageIcon(img);
    }

}