
package prototipo.sistema.contable.modelo;

public class DetalleTransaccion {

    private String numeroDocumento;
    private int secuencia;
    private int numeroCuenta;
    private double debito;
    private double credito;
    private String comentario;

    // Constructor: recibe los datos de cada movimiento.
    public DetalleTransaccion(
            String numeroDocumento,
            int secuencia,
            int numeroCuenta,
            double debito,
            double credito,
            String comentario) {

        this.numeroDocumento = numeroDocumento;
        this.secuencia = secuencia;
        this.numeroCuenta = numeroCuenta;
        this.debito = debito;
        this.credito = credito;
        this.comentario = comentario;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public int getSecuencia() {
        return secuencia;
    }

    public void setSecuencia(int secuencia) {
        this.secuencia = secuencia;
    }

    public int getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(int numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public double getDebito() {
        return debito;
    }

    public void setDebito(double debito) {
        this.debito = debito;
    }

    public double getCredito() {
        return credito;
    }

    public void setCredito(double credito) {
        this.credito = credito;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}

