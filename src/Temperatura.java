public class Temperatura {

    String ciudad;
    String fecha;
    double grados;

    public Temperatura(String ciudad, String fecha, double grados) {
        this.ciudad = ciudad;
        this.fecha = fecha;
        this.grados = grados;
    }

    public String getCiudad() { return ciudad; }
    public String getFecha()  { return fecha; }
    public double getGrados() { return grados; }
}
