package cl.duoc.embotelladora.modelo;

public class BebidaNatural extends Producto {

    private static final double RECARGO_MAXIMO_FRUTA = 0.25;

    private double porcentajeFruta;
    private boolean contieneConservantes;

    public BebidaNatural(String codigo, String nombre, double precioUnitario, int stock, int volumenMl,
                         double porcentajeFruta, boolean contieneConservantes) {
        super(codigo, nombre, precioUnitario, stock, volumenMl);
        setPorcentajeFruta(porcentajeFruta);
        setContieneConservantes(contieneConservantes);
    }

    public double getPorcentajeFruta() {
        return porcentajeFruta;
    }

    public void setPorcentajeFruta(double porcentajeFruta) {
        if (porcentajeFruta <= 0 || porcentajeFruta > 100) {
            throw new IllegalArgumentException("El porcentaje de fruta debe estar entre 1 y 100.");
        }
        this.porcentajeFruta = porcentajeFruta;
    }

    public boolean isContieneConservantes() {
        return contieneConservantes;
    }

    public void setContieneConservantes(boolean contieneConservantes) {
        this.contieneConservantes = contieneConservantes;
    }

    @Override
    public double calcularPrecio() {
        double recargo = getPrecioUnitario() * (porcentajeFruta / 100.0) * RECARGO_MAXIMO_FRUTA;
        return getPrecioUnitario() + recargo;
    }

    @Override
    public String obtenerDescripcion() {
        String textoConservantes = contieneConservantes ? "Sí" : "No";
        return "Natural | Fruta: " + porcentajeFruta + "% | Conservantes: "
                + textoConservantes + " | " + getVolumenMl() + " ml";
    }

    @Override
    public String getTipo() {
        return "Bebida Natural";
    }
}
