
package prototipo.sistema.contable.modelo;

public class CuentaContable {

    private int numeroCuenta;
    private String descripcion;
    private String tipoCuenta;
    private int nivelCuenta;
    private int cuentaPadre;
    private String grupoCuenta;
    private String fechaCreacion;
    private String horaCreacion;
    private double debitoAcumulado;
    private double creditoAcumulado;
    private double balance;
    private String estado;

    public CuentaContable(int numeroCuenta, String descripcion,
            String tipoCuenta, int nivelCuenta, int cuentaPadre,
            String grupoCuenta, String fechaCreacion, String horaCreacion,
            double debitoAcumulado, double creditoAcumulado,
            double balance, String estado) {

        this.numeroCuenta = numeroCuenta;
        this.descripcion = descripcion;
        this.tipoCuenta = tipoCuenta;
        this.nivelCuenta = nivelCuenta;
        this.cuentaPadre = cuentaPadre;
        this.grupoCuenta = grupoCuenta;
        this.fechaCreacion = fechaCreacion;
        this.horaCreacion = horaCreacion;
        this.debitoAcumulado = debitoAcumulado;
        this.creditoAcumulado = creditoAcumulado;
        this.balance = balance;
        this.estado = estado;
    }

    public int getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(int numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public int getNivelCuenta() {
        return nivelCuenta;
    }

    public void setNivelCuenta(int nivelCuenta) {
        this.nivelCuenta = nivelCuenta;
    }

    public int getCuentaPadre() {
        return cuentaPadre;
    }

    public void setCuentaPadre(int cuentaPadre) {
        this.cuentaPadre = cuentaPadre;
    }

    public String getGrupoCuenta() {
        return grupoCuenta;
    }

    public void setGrupoCuenta(String grupoCuenta) {
        this.grupoCuenta = grupoCuenta;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getHoraCreacion() {
        return horaCreacion;
    }

    public void setHoraCreacion(String horaCreacion) {
        this.horaCreacion = horaCreacion;
    }

    public double getDebitoAcumulado() {
        return debitoAcumulado;
    }

    public void setDebitoAcumulado(double debitoAcumulado) {
        this.debitoAcumulado = debitoAcumulado;
    }

    public double getCreditoAcumulado() {
        return creditoAcumulado;
    }

    public void setCreditoAcumulado(double creditoAcumulado) {
        this.creditoAcumulado = creditoAcumulado;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    public String getEstado() {
    return estado;
    }

    public void setEstado(String estado) {
    this.estado = estado;
    }
}

