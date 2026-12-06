package cl.duoc.embotelladora.modelo;

public class BebidaCarbonatada extends Producto implements Retornable {

    private static final double RECARGO_POR_NIVEL_GAS = 0.02;

    private double nivelGasificacion;
    private String sabor;
    private boolean envaseRetornable;

    public BebidaCarbonatada(String codigo, String nombre, double precioUnitario, int stock, int volumenMl,
                             double nivelGasificacion, String sabor, boolean envaseRetornable) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        setNivelGasificacion(nivelGasificacion);
        setSabor(sabor);
        setEnvaseRetornable(envaseRetornable);
    }

    public double getNivelGasificacion() {
        return nivelGasificacion;
    }

    public void setNivelGasificacion(double nivelGasificacion) {
        if (nivelGasificacion <= 0) {
            throw new IllegalArgumentException("El nivel de gasificación debe ser mayor que cero.");
        }
        this.nivelGasificacion = nivelGasificacion;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        if (sabor == null || sabor.trim().isEmpty()) {
            throw new IllegalArgumentException("El sabor de la bebida carbonatada no puede estar vacío.");
        }
        this.sabor = sabor.trim();
    }

    @Override
    public boolean tieneEnvaseRetornable() {
        return envaseRetornable;
    }

    @Override
    public void setEnvaseRetornable(boolean envaseRetornable) {
        this.envaseRetornable = envaseRetornable;
    }

    @Override
    public double calcularPrecio() {
        double recargo = getPrecioUnitario() * (nivelGasificacion * RECARGO_POR_NIVEL_GAS);
        return getPrecioUnitario() + recargo;
    }

    @Override
    public String obtenerDescripcion() {
        String textoEnvase = envaseRetornable ? "Retornable" : "Desechable";
        return "Sabor: " + sabor + " | Gas: " + nivelGasificacion + " | " + textoEnvase + " | " + getVolumenMl() + " ml";
    }

    @Override
    public String getTipo() {
        return "Bebida Carbonatada";
    }
}
