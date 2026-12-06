package modelo;

public class Movimiento {
    private String idMovimiento;
    private String usuarioPropietario;
    private String tipo;
    private double valor;
    private String fecha;
    private String descripcion;

    public Movimiento(String idMovimiento, String usuarioPropietario, String tipo, double valor, String fecha, String descripcion) {
        this.idMovimiento = idMovimiento;
        this.usuarioPropietario = usuarioPropietario;
        this.tipo = tipo;
        this.valor = valor;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    public String getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(String idMovimiento) { this.idMovimiento = idMovimiento; }

    public String getUsuarioPropietario() { return usuarioPropietario; }
    public void setUsuarioPropietario(String usuarioPropietario) { this.usuarioPropietario = usuarioPropietario; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
