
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

                if (datos.length == 8) {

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

                if (datos.length == 6) {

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
    // VALIDAR QUE LA CUENTA PUEDA UTILIZARSE EN UNA TRANSACCIÓN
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
    // GUARDAR UNA TRANSACCIÓN
    // =====================================================

    public void guardarTransaccion(
            CabeceraTransaccion cabecera,
            List<DetalleTransaccion> detalles) throws IOException {

        // Una transacción debe tener como mínimo dos detalles.
        if (detalles == null || detalles.size() < 2) {
            throw new IOException(
                    "La transacción debe tener al menos dos detalles.");
        }

        // Verificar que el número de documento no esté registrado.
        if (buscarCabecera(cabecera.getNumeroDocumento()) != null) {
            throw new IOException(
                    "Ya existe una transacción con ese número de documento.");
        }

        double totalDebito = 0;
        double totalCredito = 0;

        // Validar las cuentas y calcular los totales.
        for (DetalleTransaccion detalle : detalles) {

            if (!detalle.getNumeroDocumento()
                    .equalsIgnoreCase(cabecera.getNumeroDocumento())) {

                throw new IOException(
                        "El número de documento de un detalle no coincide.");
            }

            if (!cuentaValida(detalle.getNumeroCuenta())) {
                throw new IOException(
                        "La cuenta " + detalle.getNumeroCuenta()
                        + " no existe, está inactiva o no es de tipo Detalle.");
            }

            // Cada detalle debe tener débito o crédito, pero no ambos.
            if (detalle.getDebito() < 0 || detalle.getCredito() < 0
                    || (detalle.getDebito() > 0
                    && detalle.getCredito() > 0)
                    || (detalle.getDebito() == 0
                    && detalle.getCredito() == 0)) {

                throw new IOException(
                        "Cada detalle debe tener un débito o un crédito válido.");
            }

            totalDebito += detalle.getDebito();
            totalCredito += detalle.getCredito();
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
        }
    }
}

