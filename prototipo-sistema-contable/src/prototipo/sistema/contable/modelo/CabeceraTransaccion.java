
package prototipo.sistema.contable.modelo;

public class CabeceraTransaccion {

    private String numeroDocumento;
    private String tipoDocumento;
    private String fecha;
    private String hora;
    private String descripcion;
    private double monto;
    private String fechaActualizacion;
    private boolean estatus;
    private String hechoPor;

    // Constructor: recibe todos los datos de la cabecera.
   
    // Constructor original: se conserva para no afectar
    // las partes del proyecto que todavía lo utilizan.
    public CabeceraTransaccion(
            String numeroDocumento,
            String tipoDocumento,
            String fecha,
            String hora,
            String descripcion,
            double monto,
            String fechaActualizacion,
            boolean estatus) {

        this(
                numeroDocumento,
                tipoDocumento,
                fecha,
                hora,
                descripcion,
                monto,
                fechaActualizacion,
                estatus,
                ""
        );
    }

    // Nuevo constructor: incluye el usuario que realizó la transacción.
    public CabeceraTransaccion(
            String numeroDocumento,
            String tipoDocumento,
            String fecha,
            String hora,
            String descripcion,
            double monto,
            String fechaActualizacion,
            boolean estatus,
            String hechoPor) {

        this.numeroDocumento = numeroDocumento;
        this.tipoDocumento = tipoDocumento;
        this.fecha = fecha;
        this.hora = hora;
        this.descripcion = descripcion;
        this.monto = monto;
        this.fechaActualizacion = fechaActualizacion;
        this.estatus = estatus;
        this.hechoPor = hechoPor;
    }


    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(String fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public boolean isEstatus() {
        return estatus;
    }

    public void setEstatus(boolean estatus) {
        this.estatus = estatus;
    }
    
    public String getHechoPor() {
    return hechoPor;
}
}

