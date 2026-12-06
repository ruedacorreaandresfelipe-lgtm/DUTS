package modelo;

public class Inscripcion {
    private String usuarioEstudiante;
    private String codigoNovedad;
    private String fechaInscripcion;

    public Inscripcion(String usuarioEstudiante, String codigoNovedad, String fechaInscripcion) {
        this.usuarioEstudiante = usuarioEstudiante;
        this.codigoNovedad = codigoNovedad;
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getUsuarioEstudiante() { return usuarioEstudiante; }
    public void setUsuarioEstudiante(String usuarioEstudiante) { this.usuarioEstudiante = usuarioEstudiante; }

    public String getCodigoNovedad() { return codigoNovedad; }
    public void setCodigoNovedad(String codigoNovedad) { this.codigoNovedad = codigoNovedad; }

    public String getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(String fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }
}
