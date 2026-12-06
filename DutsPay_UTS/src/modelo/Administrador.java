package modelo;

public class Administrador extends Persona {
    private String dependencia;

    public Administrador(String documento, String nombre, String usuario, String clave, String correo, String dependencia) {
        super(documento, nombre, usuario, clave, correo);
        this.dependencia = dependencia;
    }

    @Override
    public String obtenerRol() {
        return "ADMINISTRADOR";
    }

    public String getDependencia() { return dependencia; }
    public void setDependencia(String dependencia) { this.dependencia = dependencia; }
}
