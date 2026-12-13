package cl.duoc.gym.model;

public class MembresiaPremium extends Membresia{

    public static final String TIPO = "Premium";
    private static final double COSTO_ENTRENADOR = 15000;
    private static final double DESCUENTO_PERMANENCIA = 0.10;

    private boolean incluyeEntrenador;

    public MembresiaPremium(String codigo, double precioBase, int duracionMeses, boolean activa, int idSocio, boolean incluyeEntrenador) {
        super(codigo, precioBase, duracionMeses, activa, idSocio);
        this.incluyeEntrenador = incluyeEntrenador;
    }

    public boolean isIncluyeEntrenador() {
        return incluyeEntrenador;
    }

    public void setIncluyeEntrenador(boolean incluyeEntrenador) {
        this.incluyeEntrenador = incluyeEntrenador;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoFinal() {
        double costo = getPrecioBase() * getDuracionMeses();
        if (incluyeEntrenador) {
            costo += COSTO_ENTRENADOR * getDuracionMeses();
        }
        if (getDuracionMeses() >= 6) {
            costo -= costo * DESCUENTO_PERMANENCIA;
        }
        return costo;
    }

}