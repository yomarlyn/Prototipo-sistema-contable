
package prototipo.sistema.contable.datos;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import prototipo.sistema.contable.modelo.CuentaContable;

public class ArchivoCatalogoCuentas {

    // Archivo principal donde se guardará el catálogo.
    private final File archivo;

    // Archivo que conservará una copia de seguridad del catálogo.
    private final File archivoRespaldo;

    // Constructor: establece los nombres de los archivos.
    public ArchivoCatalogoCuentas() {

        archivo = new File("catalogo_cuentas.txt");

        archivoRespaldo = new File("catalogo_cuentas_respaldo.txt");

        System.out.println("Ubicación del catálogo: "
                + archivo.getAbsolutePath());
    }

    // =========================================================
    // 1. CARGAR TODAS LAS CUENTAS
    // =========================================================

    // Lee el archivo TXT y convierte cada línea en una cuenta.
    public ArrayList<CuentaContable> cargarCuentas()
            throws IOException {

        ArrayList<CuentaContable> cuentas = new ArrayList<>();

        // Si el archivo todavía no existe, devuelve una lista vacía.
        if (!archivo.exists()) {
            return cuentas;
        }

        // Leer todas las líneas utilizando codificación UTF-8.
        List<String> lineas = Files.readAllLines(
                archivo.toPath(), StandardCharsets.UTF_8);

        int numeroLinea = 0;

        for (String linea : lineas) {

            numeroLinea++;

            // Ignorar las líneas vacías.
            if (linea.trim().isEmpty()) {
                continue;
            }

            // Separar los campos utilizando punto y coma.
            String[] datos = linea.split(";", -1);

            // Se aceptan registros de 11 campos (sin estado)
            // y de 12 campos (incluyendo estado).
            if (datos.length != 11 && datos.length != 12) {
                throw new IOException(
                        "Formato incorrecto en la línea "
                        + numeroLinea);
            }

            try {

                // Convertir los datos numéricos.
                int numeroCuenta = Integer.parseInt(datos[0]);
                int nivelCuenta = Integer.parseInt(datos[3]);
                int cuentaPadre = Integer.parseInt(datos[4]);

                double debito = Double.parseDouble(datos[8]);
                double credito = Double.parseDouble(datos[9]);
                double balance = Double.parseDouble(datos[10]);
        
                // Los registros antiguos tendrán estado ACTIVO.
                String estado = "ACTIVO";

                if (datos.length == 12 &&
                        !datos[11].trim().isEmpty()) {
                    estado = datos[11];
                }

                // Crear el objeto con los datos recuperados.
                CuentaContable cuenta = new CuentaContable(
                        numeroCuenta,
                        datos[1],
                        datos[2],
                        nivelCuenta,
                        cuentaPadre,
                        datos[5],
                        datos[6],
                        datos[7],
                        debito,
                        credito,
                        balance,
                        estado
                );

                // Agregar la cuenta a la lista.
                cuentas.add(cuenta);

            } catch (NumberFormatException e) {

                // Informar si algún campo numérico está mal escrito.
                throw new IOException(
                        "Dato numérico incorrecto en la línea "
                        + numeroLinea, e);
            }
        }

        return cuentas;
    }

    // =========================================================
    // 2. GUARDAR TODAS LAS CUENTAS
    // =========================================================

    // Convierte la lista de cuentas en líneas de texto y las guarda.
    public void guardarCuentas(List<CuentaContable> cuentas)
            throws IOException {

        if (cuentas == null) {
            throw new IllegalArgumentException(
                    "La lista de cuentas no puede ser nula.");
        }

        List<String> lineas = new ArrayList<>();

        // Recorrer todas las cuentas para preparar sus registros.
        for (CuentaContable c : cuentas) {

            if (c == null) {
                throw new IOException(
                        "La lista contiene una cuenta nula.");
            }

            String linea =
                    c.getNumeroCuenta() + ";" +
                    limpiar(c.getDescripcion()) + ";" +
                    limpiar(c.getTipoCuenta()) + ";" +
                    c.getNivelCuenta() + ";" +
                    c.getCuentaPadre() + ";" +
                    limpiar(c.getGrupoCuenta()) + ";" +
                    limpiar(c.getFechaCreacion()) + ";" +
                    limpiar(c.getHoraCreacion()) + ";" +
                    c.getDebitoAcumulado() + ";" +
                    c.getCreditoAcumulado() + ";" +
                    c.getBalance() + ";" +
                    limpiar(c.getEstado());

            lineas.add(linea);
        }

        // Escribir primero en un archivo temporal.
        // Así evitamos reemplazar directamente el archivo principal.
        File temporal = new File("catalogo_cuentas_temp.txt");

        Files.write(
                temporal.toPath(),
                lineas,
                StandardCharsets.UTF_8
        );

        // Reemplazar el archivo principal con el archivo temporal.
        try {

            Files.move(
                    temporal.toPath(),
                    archivo.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (IOException e) {

            // Si ocurre un error, intentar eliminar el temporal.
            temporal.delete();

            throw e;
        }
    }

    // =========================================================
    // 3. CREAR UNA COPIA DE SEGURIDAD
    // =========================================================

    // Copia el catálogo actual al archivo de respaldo.
    public boolean crearRespaldo() throws IOException {

        // No se puede respaldar un archivo que no existe.
        if (!archivo.exists()) {
            return false;
        }

        // Copiar el archivo principal al archivo de respaldo.
        Files.copy(
                archivo.toPath(),
                archivoRespaldo.toPath(),
                StandardCopyOption.REPLACE_EXISTING
        );

        return true;
    }

    // =========================================================
    // 4. AGREGAR UNA CUENTA NUEVA
    // =========================================================

    public boolean agregarCuenta(CuentaContable nuevaCuenta)
            throws IOException {

        // Comprobar que la cuenta y sus datos obligatorios existan.
        if (!datosValidos(nuevaCuenta)) {
            return false;
        }

        ArrayList<CuentaContable> cuentas = cargarCuentas();

        // Comprobar que el número de cuenta no esté repetido.
        if (buscarCuentaEnLista(
                cuentas, nuevaCuenta.getNumeroCuenta()) != null) {
            return false;
        }

        // Toda cuenta nueva comienza activa.
        nuevaCuenta.setEstado("ACTIVO");

        // Agregar la cuenta y guardar la lista actualizada.
        cuentas.add(nuevaCuenta);

        guardarCuentas(cuentas);

        return true;
    }

    // =========================================================
    // 5. BUSCAR UNA CUENTA
    // =========================================================

    // Busca una cuenta por su número y devuelve el objeto encontrado.
    public CuentaContable buscarCuenta(int numeroCuenta)
            throws IOException {

        ArrayList<CuentaContable> cuentas = cargarCuentas();

        return buscarCuentaEnLista(cuentas, numeroCuenta);
    }

    // Método auxiliar para buscar dentro de una lista ya cargada.
    private CuentaContable buscarCuentaEnLista(
            List<CuentaContable> cuentas, int numeroCuenta) {

        for (CuentaContable c : cuentas) {

            if (c.getNumeroCuenta() == numeroCuenta) {
                return c;
            }
        }

        return null;
    }

    // =========================================================
    // 6. MODIFICAR UNA CUENTA
    // =========================================================

    public boolean modificarCuenta(
            int numeroCuenta, CuentaContable cuentaModificada)
            throws IOException {

        if (!datosValidos(cuentaModificada)) {
            return false;
        }

        ArrayList<CuentaContable> cuentas = cargarCuentas();

        // Buscar la cuenta que se desea modificar.
        CuentaContable cuentaOriginal =
                buscarCuentaEnLista(cuentas, numeroCuenta);

        if (cuentaOriginal == null) {
            return false;
        }

        // No permitir modificar cuentas que tengan balance.
        if (Math.abs(cuentaOriginal.getBalance()) > 0.000001) {
            return false;
        }

        // Conservar la información que no debe cambiarse.
        cuentaModificada.setNumeroCuenta(
                cuentaOriginal.getNumeroCuenta());

        cuentaModificada.setFechaCreacion(
                cuentaOriginal.getFechaCreacion());

        cuentaModificada.setHoraCreacion(
                cuentaOriginal.getHoraCreacion());

        cuentaModificada.setDebitoAcumulado(
                cuentaOriginal.getDebitoAcumulado());

        cuentaModificada.setCreditoAcumulado(
                cuentaOriginal.getCreditoAcumulado());

        cuentaModificada.setBalance(
                cuentaOriginal.getBalance());

        cuentaModificada.setEstado(
                cuentaOriginal.getEstado());

        // Encontrar la posición de la cuenta original.
        int posicion = cuentas.indexOf(cuentaOriginal);

        // Reemplazarla por los datos modificados.
        cuentas.set(posicion, cuentaModificada);

        // Guardar los cambios en el archivo.
        guardarCuentas(cuentas);

        return true;
    }

    // =========================================================
    // 7. DESACTIVAR UNA CUENTA
    // =========================================================

    // Cambia el estado de una cuenta sin borrar su información.
    public boolean desactivarCuenta(int numeroCuenta)
            throws IOException {

        ArrayList<CuentaContable> cuentas = cargarCuentas();

        for (CuentaContable c : cuentas) {

            if (c.getNumeroCuenta() == numeroCuenta) {

                // Si ya está inactiva, no hay nada que cambiar.
                if ("INACTIVO".equalsIgnoreCase(c.getEstado())) {
                    return true;
                }

                c.setEstado("INACTIVO");

                guardarCuentas(cuentas);

                return true;
            }
        }

        return false;
    }

    // =========================================================
    // 8. REACTIVAR UNA CUENTA
    // =========================================================

    // Permite habilitar nuevamente una cuenta desactivada.
    public boolean reactivarCuenta(int numeroCuenta)
            throws IOException {

        ArrayList<CuentaContable> cuentas = cargarCuentas();

        for (CuentaContable c : cuentas) {

            if (c.getNumeroCuenta() == numeroCuenta) {

                c.setEstado("ACTIVO");

                guardarCuentas(cuentas);

                return true;
            }
        }

        return false;
    }
    
    // =========================================================
    // ELIMINAR UNA CUENTA
    // =========================================================

    // Borra definitivamente una cuenta del archivo.
    // Devuelve false si la cuenta no existe.
    public boolean eliminarCuenta(int numeroCuenta)
            throws IOException {

        ArrayList<CuentaContable> cuentas = cargarCuentas();

        CuentaContable cuenta =
                buscarCuentaEnLista(cuentas, numeroCuenta);

        // Verificar que la cuenta exista.
        if (cuenta == null) {
            return false;
        }

        cuentas.remove(cuenta);

        guardarCuentas(cuentas);

        return true;
    }

    // =========================================================
    // 9. VALIDAR LOS DATOS OBLIGATORIOS
    // =========================================================

    // Comprueba que los campos obligatorios tengan información.
    
// Comprueba que los campos obligatorios tengan información.
// El grupo contable puede quedar vacío porque algunas cuentas
// de la tabla entregada por el profesor no tienen ese dato.
private boolean datosValidos(CuentaContable c) {

    if (c == null) {
        return false;
    }

    return c.getNumeroCuenta() > 0
            && c.getDescripcion() != null
            && !c.getDescripcion().trim().isEmpty()
            && c.getTipoCuenta() != null
            && !c.getTipoCuenta().trim().isEmpty()
            && c.getNivelCuenta() > 0
            && c.getCuentaPadre() >= 0
            && c.getFechaCreacion() != null
            && !c.getFechaCreacion().trim().isEmpty()
            && c.getHoraCreacion() != null
            && !c.getHoraCreacion().trim().isEmpty();
}
    // =========================================================
    // 10. LIMPIAR LOS DATOS ANTES DE GUARDARLOS
    // =========================================================

    // Evita que los separadores dañen lasolo estructura del archivo.
    private String limpiar(String texto) {

        if (texto == null) {
            return "";
        }

        return texto.replace(";", ",")
                    .replace("\n", " ")
                    .replace("\r", " ");
    }
}

