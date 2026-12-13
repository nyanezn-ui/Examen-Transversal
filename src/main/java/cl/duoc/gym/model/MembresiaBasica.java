package cl.duoc.gym.model;

public class MembresiaBasica extends Membresia{

    public static final String TIPO = "Básica";
    private static final double RECARGO_MENSUAL = 0.10;

    private double costoMatricula;

    public MembresiaBasica(String codigo, double precioBase, int duracionMeses,
                           boolean activa, int idSocio, double costoMatricula) {
        super(codigo, precioBase, duracionMeses, activa, idSocio);
        setCostoMatricula(costoMatricula);
    }

    public double getCostoMatricula() {
        return costoMatricula;
    }

    public void setCostoMatricula(double costoMatricula) {
        if (costoMatricula < 0) {
            throw new IllegalArgumentException("El costo de matrícula no puede ser negativo.");
        }
        this.costoMatricula = costoMatricula;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoFinal() {
        double costo = getPrecioBase() * getDuracionMeses();
        if (getDuracionMeses() == 1) {
            costo += costo * RECARGO_MENSUAL;
        }
        return costo + costoMatricula;
    }
}