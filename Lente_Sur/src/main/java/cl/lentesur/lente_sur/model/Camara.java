package cl.lentesur.lente_sur.model;

public class Camara extends Equipo {

    private int cantidadLentes;
    private String tipoCamara;

    public Camara() {
    }

    public Camara(int idEquipo, String codigo, String marca, String modelo, int anio,
                  double precioBase, String estado, int idCliente,
                  int cantidadLentes, String tipoCamara) {
        super(idEquipo, codigo, marca, modelo, anio, precioBase, estado, idCliente);
        this.cantidadLentes = cantidadLentes;
        this.tipoCamara = tipoCamara;
    }

    @Override
    public String getTipoEquipo() {
        return "CAMARA";
    }

    @Override
    public double calcularValor() {
        return getPrecioBase() + (cantidadLentes * 5000.0);
    }

    @Override
    public boolean requiereMantenimiento() {
        return !verificarEstado() || cantidadLentes <= 0;
    }

    public int getCantidadLentes() {
        return cantidadLentes;
    }

    public void setCantidadLentes(int cantidadLentes) {
        this.cantidadLentes = cantidadLentes;
    }

    public String getTipoCamara() {
        return tipoCamara;
    }

    public void setTipoCamara(String tipoCamara) {
        this.tipoCamara = tipoCamara;
    }
}