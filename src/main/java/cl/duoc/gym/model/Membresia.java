package cl.duoc.gym.model;

public abstract class Membresia implements Activable{

    private int id;
    private String codigo;
    private double precioBase;
    private int duracionMeses;
    private boolean activa;
    private int idSocio;

    protected Membresia(String codigo, double precioBase, int duracionMeses, boolean activa, int idSocio) {
        setCodigo(codigo);
        setPrecioBase(precioBase);
        setDuracionMeses(duracionMeses);
        this.activa = activa;
        setIdSocio(idSocio);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la membresía no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        }
        this.precioBase = precioBase;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        if (duracionMeses <= 0 || duracionMeses > 24) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 24 meses.");
        }
        this.duracionMeses = duracionMeses;
    }

    @Override
    public boolean isActiva() {
        return activa;
    }

    @Override
    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        if (idSocio <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un socio válido.");
        }
        this.idSocio = idSocio;
    }

    public abstract String getTipo();

    public abstract double calcularCostoFinal();
}
