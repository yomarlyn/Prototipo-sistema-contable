

package prototipo.sistema.contable.datos;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import prototipo.sistema.contable.modelo.CabeceraTransaccion;
import prototipo.sistema.contable.modelo.DetalleTransaccion;

public class PruebaArchivosTransacciones {

    public static void main(String[] args) {

        try {

            // Crear el objeto encargado de manejar los archivos.
            ArchivoTransacciones archivo =
                    new ArchivoTransacciones();

            // Preparar los archivos TXT.
            archivo.prepararArchivos();

            // Crear la cabecera de la transacción DOC-001.
            CabeceraTransaccion cabecera =
                    new CabeceraTransaccion(
                            "DOC-001",
                            "Doc. Interno",
                            "1/12/2025",
                            "09:00 AM",
                            "Reportar inversión inicial",
                            0.0,
                            "",
                            false
                    );

            // Crear la lista de detalles.
            List<DetalleTransaccion> detalles = new ArrayList<>();

            // Primer detalle: débito a Banco Popular.
            detalles.add(
                    new DetalleTransaccion(
                            "DOC-001",
                            1,
                            11021,
                            500000.00,
                            0.00,
                            "Depósito Banco Popular"
                    )
            );

            // Segundo detalle: crédito a Capital Social.
            detalles.add(
                    new DetalleTransaccion(
                            "DOC-001",
                            2,
                            3101,
                            0.00,
                            500000.00,
                            "Inicial Cuenta de Capital"
                    )
            );

            // Guardar la transacción en los archivos TXT.
            archivo.guardarTransaccion(cabecera, detalles);

            System.out.println("TRANSACCIÓN GUARDADA CORRECTAMENTE.");

            // Comprobar los datos almacenados.
            CabeceraTransaccion encontrada =
                    archivo.buscarCabecera("DOC-001");

            List<DetalleTransaccion> detallesGuardados =
                    archivo.buscarDetalles("DOC-001");

            System.out.println("Documento: "
                    + encontrada.getNumeroDocumento());

            System.out.println("Monto: RD$ "
                    + encontrada.getMonto());

            System.out.println("Cantidad de detalles: "
                    + detallesGuardados.size());

        } catch (IOException e) {

            System.out.println("ERROR: " + e.getMessage());
        }
    }
}
