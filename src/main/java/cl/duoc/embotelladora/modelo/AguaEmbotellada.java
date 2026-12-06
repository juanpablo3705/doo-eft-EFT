package cl.duoc.embotelladora.modelo;

public class AguaEmbotellada extends Producto {

    private static final double RECARGO_MINERAL = 0.15;
    private static final double RECARGO_SABORIZADA = 0.10;

    private String tipoAgua;
    private String origen;

    public AguaEmbotellada(String codigo, String nombre, double precioUnitario, int stock, int volumenMl,
                           String tipoAgua, String origen) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        setTipoAgua(tipoAgua);
        setOrigen(origen);
    }

    public String getTipoAgua() {
        return tipoAgua;
    }

    public void setTipoAgua(String tipoAgua) {
        if (tipoAgua == null || tipoAgua.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de agua no puede estar vacío.");
        }
        String texto = tipoAgua.trim();
        if (texto.equalsIgnoreCase("Purificada")) {
            this.tipoAgua = "Purificada";
        } else if (texto.equalsIgnoreCase("Mineral")) {
            this.tipoAgua = "Mineral";
        } else if (texto.equalsIgnoreCase("Saborizada")) {
            this.tipoAgua = "Saborizada";
        } else {
            throw new IllegalArgumentException("El tipo de agua debe ser Purificada, Mineral o Saborizada.");
        }
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("El origen del agua no puede estar vacío.");
        }
        this.origen = origen.trim();
    }

    @Override
    public double calcularPrecio() {
        if (tipoAgua.equals("Mineral")) {
            return getPrecioUnitario() + getPrecioUnitario() * RECARGO_MINERAL;
        } else if (tipoAgua.equals("Saborizada")) {
            return getPrecioUnitario() + getPrecioUnitario() * RECARGO_SABORIZADA;
        }
        return getPrecioUnitario();
    }

    @Override
    public String obtenerDescripcion() {
        return "Agua " + tipoAgua + " | Origen: " + origen + " | " + getVolumenMl() + " ml";
    }

    @Override
    public String getTipo() {
        return "Agua Embotellada";
    }
}
