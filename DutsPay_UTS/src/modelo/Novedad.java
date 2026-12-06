package modelo;

public class Novedad {
    private String codigo;
    private String titulo;
    private String categoria;
    private String fecha;
    private double recompensaDuts;
    private int cuposTotales;
    private int cuposDisponibles;

    public Novedad(String codigo, String titulo, String categoria, String fecha,
                   double recompensaDuts, int cuposTotales, int cuposDisponibles) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.categoria = categoria;
        this.fecha = fecha;
        this.recompensaDuts = recompensaDuts;
        this.cuposTotales = cuposTotales;
        this.cuposDisponibles = cuposDisponibles;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public double getRecompensaDuts() { return recompensaDuts; }
    public void setRecompensaDuts(double recompensaDuts) { this.recompensaDuts = recompensaDuts; }

    public int getCuposTotales() { return cuposTotales; }
    public void setCuposTotales(int cuposTotales) { this.cuposTotales = cuposTotales; }

    public int getCuposDisponibles() { return cuposDisponibles; }
    public void setCuposDisponibles(int cuposDisponibles) { this.cuposDisponibles = cuposDisponibles; }
}
