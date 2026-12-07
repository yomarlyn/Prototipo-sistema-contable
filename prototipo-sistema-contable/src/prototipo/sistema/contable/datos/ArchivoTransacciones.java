

package prototipo.sistema.contable.datos;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import prototipo.sistema.contable.modelo.CabeceraTransaccion;
import prototipo.sistema.contable.modelo.DetalleTransaccion;
import prototipo.sistema.contable.modelo.CuentaContable;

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

                if (datos.length != 8) {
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
                                    Boolean.parseBoolean(datos[7])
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

        List<CabeceraTransaccion> cabeceras = cargarCabeceras();

        for (CabeceraTransaccion cabecera : cabeceras) {

            if (cabecera.getNumeroDocumento()
                    .equalsIgnoreCase(numeroDocumento)) {

                return cabecera;
            }
        }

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
                        + cabecera.isEstatus()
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


