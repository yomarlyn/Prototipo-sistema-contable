package prototipo.sistema.contable.interfaces;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import prototipo.sistema.contable.datos.ArchivoCatalogoCuentas;
import prototipo.sistema.contable.datos.ArchivoTransacciones;
import prototipo.sistema.contable.modelo.CabeceraTransaccion;
import prototipo.sistema.contable.modelo.CuentaContable;
import prototipo.sistema.contable.modelo.DetalleTransaccion;

public class ConsultasContables {

    public static class Saldo {
        public double debito;
        public double credito;
        public int movimientos;
    }

    public static class Resultado {

        public final List<CuentaContable> cuentas = new ArrayList<>();
        public final Map<Integer, CuentaContable> mapa = new HashMap<>();
        public final Map<Integer, Saldo> saldos = new HashMap<>();
        public final Map<Integer, Integer> grupos = new HashMap<>();

        public int grupo(int numeroCuenta) {
            return grupos.getOrDefault(numeroCuenta, 0);
        }

        // true si la cuenta es el ancestro indicado o desciende de él.
        public boolean esDescendiente(int numeroCuenta, int ancestro) {

            Set<Integer> visitadas = new HashSet<>();
            CuentaContable actual = mapa.get(numeroCuenta);

            while (actual != null && visitadas.add(actual.getNumeroCuenta())) {

                if (actual.getNumeroCuenta() == ancestro) {
                    return true;
                }

                if (actual.getCuentaPadre() == 0) {
                    break;
                }

                actual = mapa.get(actual.getCuentaPadre());
            }

            return false;
        }
    }

    // Calcula los acumulados por cuenta (incluyendo cuentas padre).
    // desde y hasta pueden ser null (sin límite).
    public static Resultado calcular(Date desde, Date hasta)
            throws IOException {

        ArchivoCatalogoCuentas archivoCatalogo = new ArchivoCatalogoCuentas();
        ArchivoTransacciones archivoTransacciones = new ArchivoTransacciones();

        Resultado r = new Resultado();

        for (CuentaContable c : archivoCatalogo.cargarCuentas()) {
            r.cuentas.add(c);
            r.mapa.put(c.getNumeroCuenta(), c);
        }

        r.cuentas.sort(
                Comparator.comparingInt(CuentaContable::getNumeroCuenta));

        for (CuentaContable c : r.cuentas) {
            r.grupos.put(c.getNumeroCuenta(), buscarGrupo(c, r.mapa));
        }

        Date inicio = soloFecha(desde);
        Date fin = soloFecha(hasta);

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        formato.setLenient(false);

        // Documentos procesados dentro del rango.
        Set<String> documentos = new HashSet<>();

        for (CabeceraTransaccion cab : archivoTransacciones.cargarCabeceras()) {

            if (!cab.isEstatus()) {
                continue;
            }

            Date fecha;

            try {
                fecha = formato.parse(cab.getFecha());
            } catch (ParseException ex) {
                throw new IOException("La fecha de la transacción "
                        + cab.getNumeroDocumento()
                        + " no es válida: " + cab.getFecha(), ex);
            }

            if (inicio != null && fecha.before(inicio)) {
                continue;
            }

            if (fin != null && fecha.after(fin)) {
                continue;
            }

            documentos.add(normalizar(cab.getNumeroDocumento()));
        }

        // Acumular cada movimiento en su cuenta y en sus padres.
        for (DetalleTransaccion det : archivoTransacciones.cargarDetalles()) {

            if (!documentos.contains(normalizar(det.getNumeroDocumento()))) {
                continue;
            }

            Set<Integer> visitadas = new HashSet<>();
            CuentaContable actual = r.mapa.get(det.getNumeroCuenta());

            while (actual != null && visitadas.add(actual.getNumeroCuenta())) {

                Saldo s = r.saldos.computeIfAbsent(
                        actual.getNumeroCuenta(), k -> new Saldo());

                s.debito += det.getDebito();
                s.credito += det.getCredito();
                s.movimientos++;

                if (actual.getCuentaPadre() == 0) {
                    break;
                }

                actual = r.mapa.get(actual.getCuentaPadre());
            }
        }

        return r;
    }

    private static int buscarGrupo(CuentaContable cuenta,
            Map<Integer, CuentaContable> mapa) {

        Set<Integer> visitadas = new HashSet<>();
        CuentaContable actual = cuenta;

        while (actual != null && visitadas.add(actual.getNumeroCuenta())) {

            if (actual.getCuentaPadre() == 0) {
                int n = actual.getNumeroCuenta();
                return (n >= 1 && n <= 6) ? n : 0;
            }

            actual = mapa.get(actual.getCuentaPadre());
        }

        return 0;
    }

    private static String normalizar(String documento) {
        return documento == null
                ? "" : documento.trim().toUpperCase(Locale.ROOT);
    }

    // Quita la hora de una fecha.
    public static Date soloFecha(Date fecha) {

        if (fecha == null) {
            return null;
        }

        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        return c.getTime();
    }

    public static String nombreGrupo(int grupo) {
        switch (grupo) {
            case 1: return "Activos";
            case 2: return "Pasivos";
            case 3: return "Capital";
            case 4: return "Ingresos";
            case 5: return "Costos";
            case 6: return "Gastos";
            default: return "Sin grupo";
        }
    }

    public static boolean coincideTipo(int grupo, String tipo) {
        return tipo == null
                || tipo.equalsIgnoreCase("Todos")
                || nombreGrupo(grupo).equalsIgnoreCase(tipo);
    }

    public static boolean esDetalle(CuentaContable c) {
        return "Detalle".equalsIgnoreCase(c.getTipoCuenta());
    }

    // Grupos 1, 5 y 6 son deudores; los demás, acreedores.
    public static double balance(int grupo, Saldo s) {
        return (grupo == 1 || grupo == 5 || grupo == 6)
                ? s.debito - s.credito
                : s.credito - s.debito;
    }

    public static String dinero(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }
}