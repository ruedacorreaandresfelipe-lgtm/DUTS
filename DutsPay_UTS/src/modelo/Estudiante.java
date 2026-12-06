package modelo;

public class Estudiante extends Persona {
    private String carrera;
    private int semestre;
    private Cuenta cuenta;

    public Estudiante(String documento, String nombre, String usuario, String clave, String correo,
                      String carrera, int semestre, double saldoInicial) {
        super(documento, nombre, usuario, clave, correo);
        this.carrera = carrera;
        this.semestre = semestre;
        this.cuenta = new Cuenta("UTS-" + documento, saldoInicial);
    }

    @Override
    public String obtenerRol() {
        return "ESTUDIANTE";
    }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public Cuenta getCuenta() { return cuenta; }
    public void setCuenta(Cuenta cuenta) { this.cuenta = cuenta; }
}
