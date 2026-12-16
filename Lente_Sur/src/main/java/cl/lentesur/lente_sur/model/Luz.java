package cl.lentesur.lente_sur.model;

public class Luz extends Equipo {

    private int potenciaWatts;
    private int temperaturaColorK;

    public Luz() {
    }

    public Luz(int idEquipo, String codigo, String marca, String modelo, int anio,
               double precioBase, String estado, int idCliente,
               int potenciaWatts, int temperaturaColorK) {
        super(idEquipo, codigo, marca, modelo, anio, precioBase, estado, idCliente);
        this.potenciaWatts = potenciaWatts;
        this.temperaturaColorK = temperaturaColorK;
    }

    @Override
    public String getTipoEquipo() {
        return "LUZ";
    }

    @Override
    public double calcularValor() {
        return getPrecioBase() + (potenciaWatts * 20.0);
    }

    @Override
    public boolean requiereMantenimiento() {
        return !verificarEstado() || potenciaWatts <= 0;
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        this.potenciaWatts = potenciaWatts;
    }

    public int getTemperaturaColorK() {
        return temperaturaColorK;
    }

    public void setTemperaturaColorK(int temperaturaColorK) {
        this.temperaturaColorK = temperaturaColorK;
    }
}