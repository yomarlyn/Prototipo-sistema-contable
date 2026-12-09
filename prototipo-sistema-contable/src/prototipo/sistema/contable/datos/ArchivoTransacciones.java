

package prototipo.sistema.contable.datos;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import prototipo.sistema.contable.modelo.CabeceraTransaccion;
import prototipo.sistema.contable.modelo.DetalleTransaccion;
import prototipo.sistema.contable.modelo.CuentaContable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Locale;

public class ArchivoTransacciones {

    // Archivos donde se almacenarán las cabeceras y los detalles.
    private final File archivoCabecera;
    private final File archivoDetalle;

    // Permite consultar las cuentas del catálogo.
    private final ArchivoCatalogoCuentas archivoCatalogo;
    

    public ArchivoTransacciones() {

        archivoCabecera = new File("Cabecera transacción contable.txt");
        archivoDetalle = new File("Detalle_transacción.txt");

        archivoCatalogo = new ArchivoCatalogoCuentas();

        System.out.println("Ubicación de cabeceras: "
                + archivoCabecera.getAbsolutePath());

        System.out.println("Ubicación de detalles: "
                + archivoDetalle.getAbsolutePath());
    }

    // =====================================================
    // CREAR LOS ARCHIVOS SI TODAVÍA NO EXISTEN
    // =====================================================

    public void prepararArchivos() throws IOException {

        if (!archivoCabecera.exists()) {
            archivoCabecera.createNewFile();
        }

        if (!archivoDetalle.exists()) {
            archivoDetalle.createNewFile();
        }
    }

    // =====================================================
    // CARGAR LAS CABECERAS DE LAS TRANSACCIONES
    // =====================================================

    public List<CabeceraTransaccion> cargarCabeceras()
            throws IOException {

        List<CabeceraTransaccion> cabeceras = new ArrayList<>();

        if (!archivoCabecera.exists()) {
            return cabeceras;
        }

        try (Scanner lector = new Scanner(archivoCabecera)) {

            while (lector.hasNextLine()) {

                String linea = lector.nextLine();

                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length != 8 && datos.length != 9) {
                    throw new IOException(
                            "Existe una cabecera con formato incorrecto: "
                            + linea);
                }

                try {

                    CabeceraTransaccion cabecera =
                        new CabeceraTransaccion(
                                datos[0],
                                datos[1],
                                datos[2],
                                datos[3],
                                datos[4],
                                Double.parseDouble(datos[5]),
                                datos[6],
                                Boolean.parseBoolean(datos[7]),
                                datos.length == 9 ? datos[8] : ""
                        );

                    cabeceras.add(cabecera);

                } catch (NumberFormatException e) {

                    throw new IOException(
                            "Hay un dato numérico incorrecto en una cabecera.",
                            e);
                }
            }
        }

        return cabeceras;
    }

    // =====================================================
    // CARGAR LOS DETALLES DE LAS TRANSACCIONES
    // =====================================================

    public List<DetalleTransaccion> cargarDetalles()
            throws IOException {

        List<DetalleTransaccion> detalles = new ArrayList<>();

        if (!archivoDetalle.exists()) {
            return detalles;
        }

        try (Scanner lector = new Scanner(archivoDetalle)) {

            while (lector.hasNextLine()) {

                String linea = lector.nextLine();

                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length != 6) {
                    throw new IOException(
                            "Existe un detalle con formato incorrecto: "
                            + linea);
                }

                try {

                    DetalleTransaccion detalle =
                            new DetalleTransaccion(
                                    datos[0],
                                    Integer.parseInt(datos[1]),
                                    Integer.parseInt(datos[2]),
                                    Double.parseDouble(datos[3]),
                                    Double.parseDouble(datos[4]),
                                    datos[5]
                            );

                    detalles.add(detalle);

                } catch (NumberFormatException e) {

                    throw new IOException(
                            "Hay un dato numérico incorrecto en un detalle.",
                            e);
                }
            }
        }

        return detalles;
    }

    // =====================================================
    // BUSCAR UNA CABECERA POR SU NÚMERO DE DOCUMENTO
    // =====================================================

    public CabeceraTransaccion buscarCabecera(String numeroDocumento)
        throws IOException {

    String numeroBuscado = numeroDocumento == null
            ? ""
            : numeroDocumento.trim();

    if (numeroBuscado.isEmpty()) {
        return null;
    }

    System.out.println("\n--- BUSCANDO TRANSACCIÓN ---");
    System.out.println("Número buscado: [" + numeroBuscado + "]");
    System.out.println("Archivo consultado: "
            + archivoCabecera.getAbsolutePath());

    if (!archivoCabecera.exists()) {
        System.out.println("El archivo de cabeceras no existe.");
        return null;
    }

    List<CabeceraTransaccion> cabeceras = cargarCabeceras();

    for (CabeceraTransaccion cabecera : cabeceras) {

        String numeroRegistrado =
                cabecera.getNumeroDocumento() == null
                ? ""
                : cabecera.getNumeroDocumento().trim();

        System.out.println("Número registrado: ["
                + numeroRegistrado + "]");

        if (numeroRegistrado.equalsIgnoreCase(numeroBuscado)) {

            System.out.println("¡TRANSACCIÓN ENCONTRADA!");

            return cabecera;
        }
    }

    System.out.println("No se encontró la transacción.");
    return null;
}

    // =====================================================
    // BUSCAR LOS DETALLES DE UN DOCUMENTO
    // =====================================================

    public List<DetalleTransaccion> buscarDetalles(String numeroDocumento)
            throws IOException {

        List<DetalleTransaccion> encontrados = new ArrayList<>();

        List<DetalleTransaccion> detalles = cargarDetalles();

        for (DetalleTransaccion detalle : detalles) {

            if (detalle.getNumeroDocumento()
                    .equalsIgnoreCase(numeroDocumento)) {

                encontrados.add(detalle);
            }
        }

        return encontrados;
    }

    // =====================================================
    // VALIDAR QUE LA CUENTA PUEDA UTILIZARSE
    // =====================================================

    public boolean cuentaValida(int numeroCuenta)
            throws IOException {

        List<CuentaContable> cuentas = archivoCatalogo.cargarCuentas();

        for (CuentaContable cuenta : cuentas) {

            if (cuenta.getNumeroCuenta() == numeroCuenta) {

                // Solo se permiten cuentas de detalle activas.
                return "Detalle".equalsIgnoreCase(cuenta.getTipoCuenta())
                        && "ACTIVO".equalsIgnoreCase(cuenta.getEstado());
            }
        }

        return false;
    }

    // =====================================================
    // VALIDAR QUE UN TEXTO PUEDA GUARDARSE EN EL TXT
    // =====================================================

    private void validarTexto(String texto, String nombreCampo)
            throws IOException {

        if (texto == null || texto.trim().isEmpty()) {
            throw new IOException(
                    "El campo " + nombreCampo + " no puede estar vacío.");
        }

        // No permitir el separador ni saltos de línea dentro de un campo.
        if (texto.contains(";")
                || texto.contains("\n")
                || texto.contains("\r")) {

            throw new IOException(
                    "El campo " + nombreCampo
                    + " contiene caracteres no permitidos.");
        }
    }

    // =====================================================
    // GUARDAR UNA TRANSACCIÓN
    // =====================================================

    public void guardarTransaccion(
            CabeceraTransaccion cabecera,
            List<DetalleTransaccion> detalles) throws IOException {

        // Verificar que exista una cabecera.
        if (cabecera == null) {
            throw new IOException("No se recibió la cabecera.");
        }
        
        

        // Verificar los datos principales.
        validarTexto(
                cabecera.getNumeroDocumento(),
                "número de documento");

        validarTexto(
                cabecera.getTipoDocumento(),
                "tipo de documento");

        validarTexto(
                cabecera.getFecha(),
                "fecha");

        validarTexto(
                cabecera.getHora(),
                "hora");

        validarTexto(
                cabecera.getDescripcion(),
                "descripción");

        // Una transacción debe tener como mínimo dos detalles.
        if (detalles == null || detalles.size() < 2) {
            throw new IOException(
                    "La transacción debe tener al menos dos detalles.");
        }

        // Crear los archivos si todavía no existen.
        prepararArchivos();

        // Verificar que el documento no esté registrado.
        if (buscarCabecera(cabecera.getNumeroDocumento()) != null) {
            throw new IOException(
                    "Ya existe una transacción con ese número de documento.");
        }
        
        validarTexto(
        cabecera.getHechoPor(),
        "usuario que realizó la transacción");

        double totalDebito = 0;
        double totalCredito = 0;

        // Validar las cuentas y calcular los totales.
        for (DetalleTransaccion detalle : detalles) {

            if (detalle == null) {
                throw new IOException(
                        "La lista contiene un detalle vacío.");
            }

            validarTexto(
                    detalle.getNumeroDocumento(),
                    "número de documento del detalle");

            if (!detalle.getNumeroDocumento()
                    .equalsIgnoreCase(cabecera.getNumeroDocumento())) {

                throw new IOException(
                        "El número de documento de un detalle no coincide.");
            }

            // El comentario es opcional, pero no puede contener separadores.
            String comentario = detalle.getComentario();

            if (comentario != null
                    && (comentario.contains(";")
                    || comentario.contains("\n")
                    || comentario.contains("\r"))) {

                throw new IOException(
                        "El comentario contiene caracteres no permitidos.");
            }

            if (detalle.getSecuencia() <= 0) {
                throw new IOException(
                        "La secuencia del detalle debe ser mayor que cero.");
            }

            if (!cuentaValida(detalle.getNumeroCuenta())) {
                throw new IOException(
                        "La cuenta " + detalle.getNumeroCuenta()
                        + " no existe, está inactiva o no es de tipo Detalle.");
            }

            double debito = detalle.getDebito();
            double credito = detalle.getCredito();

            // Evitar valores negativos, infinitos o no numéricos.
            if (Double.isNaN(debito) || Double.isInfinite(debito)
                    || Double.isNaN(credito) || Double.isInfinite(credito)
                    || debito < 0 || credito < 0) {

                throw new IOException(
                        "Los importes deben ser números válidos y positivos.");
            }

            // Cada detalle debe tener débito o crédito, pero no ambos.
            if ((debito > 0 && credito > 0)
                    || (debito == 0 && credito == 0)) {

                throw new IOException(
                        "Cada detalle debe tener un débito o un crédito.");
            }

            totalDebito += debito;
            totalCredito += credito;
        }

        // La transacción debe estar balanceada.
        if (Math.abs(totalDebito - totalCredito) > 0.000001) {
            throw new IOException(
                    "La transacción no está balanceada. "
                    + "El débito debe ser igual al crédito.");
        }

        // El monto de la cabecera se calcula automáticamente.
        cabecera.setMonto(totalDebito);

        // Las transacciones nuevas quedan pendientes de cierre.
        cabecera.setEstatus(false);
        cabecera.setFechaActualizacion("");

        // Cargar los registros existentes.
        List<CabeceraTransaccion> cabeceras = cargarCabeceras();
        List<DetalleTransaccion> todosLosDetalles = cargarDetalles();

        cabeceras.add(cabecera);
        todosLosDetalles.addAll(detalles);

        // Guardar ambos archivos.
        guardarCabeceras(cabeceras);
        guardarDetalles(todosLosDetalles);
    }
    
    
    // =====================================================
    // ACTUALIZAR UNA TRANSACCIÓN EXISTENTE
    // =====================================================

    public void actualizarTransaccion(
            CabeceraTransaccion cabecera,
            List<DetalleTransaccion> detalles) throws IOException {

        if (cabecera == null) {
            throw new IOException("No se recibió la cabecera.");
        }

        String numeroDocumento =
                cabecera.getNumeroDocumento();

        validarTexto(numeroDocumento, "número de documento");

        validarTexto(cabecera.getTipoDocumento(), "tipo de documento");
        validarTexto(cabecera.getFecha(), "fecha");
        validarTexto(cabecera.getHora(), "hora");
        validarTexto(cabecera.getDescripcion(), "descripción");

        if (detalles == null || detalles.size() < 2) {
            throw new IOException(
                    "La transacción debe tener al menos dos detalles.");
        }

        // Buscar el documento original.
        List<CabeceraTransaccion> cabeceras = cargarCabeceras();

        CabeceraTransaccion original = null;

        for (CabeceraTransaccion registro : cabeceras) {

            if (registro.getNumeroDocumento()
                    .equalsIgnoreCase(numeroDocumento)) {

                original = registro;
                break;
            }
        }

        if (original == null) {
            throw new IOException(
                    "No existe una transacción con ese número de documento.");
        }

        // No permitir modificar documentos procesados.
        if (original.isEstatus()) {
            throw new IOException(
                    "No se puede modificar un documento procesado.");
        }

        double totalDebito = 0;
        double totalCredito = 0;

        // Validar los nuevos movimientos.
        for (DetalleTransaccion detalle : detalles) {

            if (detalle == null) {
                throw new IOException(
                        "La lista contiene un movimiento vacío.");
            }

            if (!detalle.getNumeroDocumento()
                    .equalsIgnoreCase(numeroDocumento)) {

                throw new IOException(
                        "El número de documento de un movimiento no coincide.");
            }

            if (detalle.getSecuencia() <= 0) {
                throw new IOException(
                        "La secuencia debe ser mayor que cero.");
            }

            if (!cuentaValida(detalle.getNumeroCuenta())) {
                throw new IOException(
                        "La cuenta " + detalle.getNumeroCuenta()
                        + " no existe, está inactiva o no es de tipo Detalle.");
            }

            String comentario = detalle.getComentario();

            if (comentario != null
                    && (comentario.contains(";")
                    || comentario.contains("\n")
                    || comentario.contains("\r"))) {

                throw new IOException(
                        "El comentario contiene caracteres no permitidos.");
            }

            double debito = detalle.getDebito();
            double credito = detalle.getCredito();

            if (Double.isNaN(debito) || Double.isInfinite(debito)
                    || Double.isNaN(credito) || Double.isInfinite(credito)
                    || debito < 0 || credito < 0) {

                throw new IOException(
                        "Los importes deben ser números válidos y positivos.");
            }

            if ((debito > 0 && credito > 0)
                    || (debito == 0 && credito == 0)) {

                throw new IOException(
                        "Cada movimiento debe tener débito o crédito, pero no ambos.");
            }

            totalDebito += debito;
            totalCredito += credito;
        }

        // Comprobar que la transacción esté balanceada.
        if (Math.abs(totalDebito - totalCredito) > 0.000001) {
            throw new IOException(
                    "La transacción no está balanceada. "
                    + "El débito debe ser igual al crédito.");
        }

        // Actualizar los datos de la cabecera existente.
        original.setTipoDocumento(cabecera.getTipoDocumento());
        original.setFecha(cabecera.getFecha());
        original.setHora(cabecera.getHora());
        original.setDescripcion(cabecera.getDescripcion());
        original.setMonto(totalDebito);

        // Mantener el documento pendiente.
        original.setEstatus(false);

        // Conservar la fecha de actualización original.
        // El documento todavía no ha sido procesado.

        // Cargar todos los detalles existentes.
        List<DetalleTransaccion> todosLosDetalles =
                cargarDetalles();

        // Eliminar solamente los movimientos del documento actual.
        todosLosDetalles.removeIf(detalle ->
                detalle.getNumeroDocumento()
                        .equalsIgnoreCase(numeroDocumento)
        );

        // Incorporar los movimientos actualizados.
        todosLosDetalles.addAll(detalles);

        // Guardar los archivos.
        guardarCabeceras(cabeceras);
        guardarDetalles(todosLosDetalles);
    }

    
    
    // =====================================================
// PROCESAR CIERRE DIARIO
// =====================================================


// =====================================================
// PROCESAR CIERRE DIARIO Y ACTUALIZAR EL CATÁLOGO
// =====================================================

public int procesarCierre(Date fechaInicial, Date fechaFinal)
        throws IOException {

    if (fechaInicial == null || fechaFinal == null) {
        throw new IOException(
                "Debe seleccionar la fecha inicial y la fecha final.");
    }

    SimpleDateFormat formatoFecha =
            new SimpleDateFormat("dd/MM/yyyy");

    formatoFecha.setLenient(false);

    Date inicial;
    Date fin;

    try {
        inicial = formatoFecha.parse(formatoFecha.format(fechaInicial));
        fin = formatoFecha.parse(formatoFecha.format(fechaFinal));

    } catch (ParseException e) {
        throw new IOException("El rango de fechas no es válido.", e);
    }

    if (inicial.after(fin)) {
        throw new IOException(
                "La fecha inicial no puede ser mayor que la fecha final.");
    }

    // Cargar todas las cabeceras.
    List<CabeceraTransaccion> cabeceras = cargarCabeceras();

    // Identificar las transacciones pendientes dentro del rango.
    List<CabeceraTransaccion> pendientes = new ArrayList<>();

    SimpleDateFormat formatoActualizacion =
            new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    String fechaCierre = formatoActualizacion.format(new Date());

    for (CabeceraTransaccion cabecera : cabeceras) {

        if (cabecera.isEstatus()) {
            continue;
        }

        Date fechaDocumento;

        try {
            fechaDocumento = formatoFecha.parse(cabecera.getFecha());

        } catch (ParseException e) {
            throw new IOException(
                    "La fecha de la transacción "
                    + cabecera.getNumeroDocumento()
                    + " no tiene un formato válido: "
                    + cabecera.getFecha(), e);
        }

        if (!fechaDocumento.before(inicial)
                && !fechaDocumento.after(fin)) {

            pendientes.add(cabecera);
        }
    }

    // Si no hay transacciones pendientes, no se modifica nada.
    if (pendientes.isEmpty()) {
        return 0;
    }

    // Obtener los números de documentos que se procesarán.
    Set<String> documentosCierre = new HashSet<>();

    for (CabeceraTransaccion cabecera : pendientes) {

        documentosCierre.add(
                normalizarDocumento(cabecera.getNumeroDocumento()));
    }

    // Cargar todos los detalles.
    List<DetalleTransaccion> todosLosDetalles = cargarDetalles();

    List<DetalleTransaccion> detallesCierre = new ArrayList<>();

    Map<String, Integer> cantidadDetalles = new HashMap<>();

    for (DetalleTransaccion detalle : todosLosDetalles) {

        String documento = normalizarDocumento(
                detalle.getNumeroDocumento());

        if (documentosCierre.contains(documento)) {

            detallesCierre.add(detalle);

            cantidadDetalles.put(
                    documento,
                    cantidadDetalles.getOrDefault(documento, 0) + 1
            );
        }
    }

    // Verificar que cada transacción tenga sus detalles.
    for (CabeceraTransaccion cabecera : pendientes) {

        String documento = normalizarDocumento(
                cabecera.getNumeroDocumento());

        if (cantidadDetalles.getOrDefault(documento, 0) < 2) {
            throw new IOException(
                    "La transacción "
                    + cabecera.getNumeroDocumento()
                    + " no tiene suficientes detalles.");
        }
    }

    // Cargar las cuentas del catálogo.
    List<CuentaContable> cuentas =
            archivoCatalogo.cargarCuentas();

    // Crear un mapa para localizar rápidamente cada cuenta.
    Map<Integer, CuentaContable> mapaCuentas = new HashMap<>();

    for (CuentaContable cuenta : cuentas) {

        if (mapaCuentas.put(
                cuenta.getNumeroCuenta(), cuenta) != null) {

            throw new IOException(
                    "Existe un número de cuenta duplicado: "
                    + cuenta.getNumeroCuenta());
        }
    }

    // Guardar cuáles cuentas recibirán movimientos.
    Set<Integer> cuentasActualizadas = new HashSet<>();

    // Acumular los movimientos de cada detalle y sus padres.
    for (DetalleTransaccion detalle : detallesCierre) {

        CuentaContable cuentaDetalle =
                mapaCuentas.get(detalle.getNumeroCuenta());

        if (cuentaDetalle == null
                || !"Detalle".equalsIgnoreCase(
                        cuentaDetalle.getTipoCuenta())) {

            throw new IOException(
                    "No se encontró una cuenta de detalle válida: "
                    + detalle.getNumeroCuenta());
        }

        double debito = detalle.getDebito();
        double credito = detalle.getCredito();

        if (Double.isNaN(debito) || Double.isInfinite(debito)
                || Double.isNaN(credito) || Double.isInfinite(credito)
                || debito < 0 || credito < 0
                || (debito > 0 && credito > 0)
                || (debito == 0 && credito == 0)) {

            throw new IOException(
                    "El detalle de la cuenta "
                    + detalle.getNumeroCuenta()
                    + " contiene importes inválidos.");
        }

        // Identificar la cuenta principal de la jerarquía.
        CuentaContable raiz =
                obtenerCuentaRaiz(cuentaDetalle, mapaCuentas);

        int grupo = raiz.getNumeroCuenta();

        if (grupo < 1 || grupo > 6) {
            throw new IOException(
                    "No se pudo identificar el grupo contable "
                    + "de la cuenta " + detalle.getNumeroCuenta());
        }

        // Recorrer la cuenta de detalle y todos sus padres.
        CuentaContable actual = cuentaDetalle;

        while (actual != null) {

            actual.setDebitoAcumulado(
                    actual.getDebitoAcumulado() + debito);

            actual.setCreditoAcumulado(
                    actual.getCreditoAcumulado() + credito);

            cuentasActualizadas.add(actual.getNumeroCuenta());

            if (actual.getCuentaPadre() == 0) {
                break;
            }

            actual = mapaCuentas.get(actual.getCuentaPadre());
        }
    }

    // Calcular el balance de todas las cuentas modificadas.
    for (int numeroCuenta : cuentasActualizadas) {

        CuentaContable cuenta = mapaCuentas.get(numeroCuenta);

        CuentaContable raiz =
                obtenerCuentaRaiz(cuenta, mapaCuentas);

        int grupo = raiz.getNumeroCuenta();

        double balance;

        if (grupo == 1 || grupo == 5 || grupo == 6) {

            balance = cuenta.getDebitoAcumulado()
                    - cuenta.getCreditoAcumulado();

        } else {

            balance = cuenta.getCreditoAcumulado()
                    - cuenta.getDebitoAcumulado();
        }

        cuenta.setBalance(balance);
    }

    // Preparar las cabeceras como procesadas.
    Map<CabeceraTransaccion, String> fechasOriginales =
            new HashMap<>();

    for (CabeceraTransaccion cabecera : pendientes) {

        fechasOriginales.put(
                cabecera,
                cabecera.getFechaActualizacion());

        cabecera.setEstatus(true);
        cabecera.setFechaActualizacion(fechaCierre);
    }

    // Guardar primero el estado de las transacciones.
    guardarCabeceras(cabeceras);

    try {

        // Guardar los nuevos acumulados del catálogo.
        archivoCatalogo.guardarCuentas(cuentas);

    } catch (IOException e) {

        // Si falla el catálogo, devolver las transacciones
        // a su estado pendiente para evitar duplicar movimientos.
        for (CabeceraTransaccion cabecera : pendientes) {

            cabecera.setEstatus(false);

            cabecera.setFechaActualizacion(
                    fechasOriginales.get(cabecera));
        }

        try {
            guardarCabeceras(cabeceras);

        } catch (IOException errorRestauracion) {
            e.addSuppressed(errorRestauracion);
        }

        throw new IOException(
                "No se pudo actualizar el catálogo de cuentas. "
                + "Se intentó restaurar el estado de las transacciones.",
                e);
    }

    return pendientes.size();
}


// =====================================================
// NORMALIZAR EL NÚMERO DE DOCUMENTO
// =====================================================

private String normalizarDocumento(String documento) {

    if (documento == null) {
        return "";
    }

    return documento.trim().toUpperCase(Locale.ROOT);
}

// =====================================================
// OBTENER LA CUENTA PRINCIPAL DE UNA JERARQUÍA
// =====================================================

private CuentaContable obtenerCuentaRaiz(
        CuentaContable cuenta,
        Map<Integer, CuentaContable> mapaCuentas)
        throws IOException {

    Set<Integer> visitadas = new HashSet<>();

    CuentaContable actual = cuenta;

    while (actual != null) {

        // Evitar ciclos dentro de la jerarquía.
        if (!visitadas.add(actual.getNumeroCuenta())) {

            throw new IOException(
                    "Se detectó un ciclo en la jerarquía de la cuenta "
                    + actual.getNumeroCuenta());
        }

        // Si no tiene padre, encontramos la cuenta principal.
        if (actual.getCuentaPadre() == 0) {
            return actual;
        }

        // Buscar su cuenta padre.
        CuentaContable padre =
                mapaCuentas.get(actual.getCuentaPadre());

        if (padre == null) {

            throw new IOException(
                    "No se encontró la cuenta padre "
                    + actual.getCuentaPadre()
                    + " de la cuenta "
                    + actual.getNumeroCuenta());
        }

        actual = padre;
    }

    throw new IOException(
            "No se pudo determinar la cuenta principal.");
}


    // =====================================================
    // GUARDAR TODAS LAS CABECERAS EN EL ARCHIVO
    // =====================================================

    private void guardarCabeceras(
            List<CabeceraTransaccion> cabeceras) throws IOException {

        try (PrintWriter escritor =
                new PrintWriter(new FileWriter(archivoCabecera))) {

            for (CabeceraTransaccion cabecera : cabeceras) {

                escritor.println(
                    cabecera.getNumeroDocumento() + ";"
                    + cabecera.getTipoDocumento() + ";"
                    + cabecera.getFecha() + ";"
                    + cabecera.getHora() + ";"
                    + cabecera.getDescripcion() + ";"
                    + cabecera.getMonto() + ";"
                    + cabecera.getFechaActualizacion() + ";"
                    + cabecera.isEstatus() + ";"
                    + cabecera.getHechoPor()
            );
            }

            // Detectar errores que PrintWriter no lanza automáticamente.
            escritor.flush();

            if (escritor.checkError()) {
                throw new IOException(
                        "No se pudieron guardar las cabeceras.");
            }
        }
    }

    // =====================================================
    // GUARDAR TODOS LOS DETALLES EN EL ARCHIVO
    // =====================================================

    private void guardarDetalles(
            List<DetalleTransaccion> detalles) throws IOException {

        try (PrintWriter escritor =
                new PrintWriter(new FileWriter(archivoDetalle))) {

            for (DetalleTransaccion detalle : detalles) {

                escritor.println(
                        detalle.getNumeroDocumento() + ";"
                        + detalle.getSecuencia() + ";"
                        + detalle.getNumeroCuenta() + ";"
                        + detalle.getDebito() + ";"
                        + detalle.getCredito() + ";"
                        + detalle.getComentario()
                );
            }

            // Detectar errores de escritura.
            escritor.flush();

            if (escritor.checkError()) {
                throw new IOException(
                        "No se pudieron guardar los detalles.");
            }
        }
    }
}


