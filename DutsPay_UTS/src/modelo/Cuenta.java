package modelo;

public class Cuenta {
    private String numeroCuenta;
    private double saldoActual;

    public Cuenta(String numeroCuenta, double saldoActual) {
        this.numeroCuenta = numeroCuenta;
        this.saldoActual = saldoActual;
    }

    public void sumarDuts(double monto) {
        this.saldoActual += monto;
    }

    public void restarDuts(double monto) {
        this.saldoActual -= monto;
    }

    public String getNumeroCuenta() { return numeroCuenta; }
    public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }

    public double getSaldoActual() { return saldoActual; }
    public void setSaldoActual(double saldoActual) { this.saldoActual = saldoActual; }
}
