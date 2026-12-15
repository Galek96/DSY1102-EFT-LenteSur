package cl.lentesur.lente_sur.model;

public abstract class Equipo implements Revisable {

    private int idEquipo;
    private String codigo;
    private String marca;
    private String modelo;
    private int anio;
    private double precioBase;
    private String estado;
    private int idCliente;

    public Equipo() {
    }

    public Equipo(int idEquipo, String codigo, String marca, String modelo, int anio,
                  double precioBase, String estado, int idCliente) {
        this.idEquipo = idEquipo;
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.precioBase = precioBase;
        this.estado = estado;
        this.idCliente = idCliente;
    }

    public abstract String getTipoEquipo();

    @Override
    public boolean verificarEstado() {
        return "DISPONIBLE".equalsIgnoreCase(estado);
    }

    @Override
    public boolean requiereMantenimiento() {
        return !"DISPONIBLE".equalsIgnoreCase(estado);
    }
    @Override
    public boolean verificarEstado() {
        return "DISPONIBLE".equalsIgnoreCase(estado);
    }

    @Override
    public boolean requiereMantenimiento() {
        return !verificarEstado();
    }

    public int getIdEquipo() {
        return idEquipo;
    }

    public void setIdEquipo(int idEquipo) {
        this.idEquipo = idEquipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }
}