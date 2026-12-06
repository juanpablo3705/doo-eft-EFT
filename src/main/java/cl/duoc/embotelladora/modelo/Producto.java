package cl.duoc.embotelladora.modelo;

public abstract class Producto {

    private String codigo;
    private String nombre;
    private double precioUnitario;
    private int stock;
    private int volumenMl;

    public Producto(String codigo, String nombre, double precioUnitario, int stock, int volumenMl) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecioUnitario(precioUnitario);
        setStock(stock);
        setVolumenMl(volumenMl);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del producto no puede estar vacío.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        if (volumenMl <= 0) {
            throw new IllegalArgumentException("El volumen del producto debe ser mayor que cero.");
        }
        this.volumenMl = volumenMl;
    }

    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("No se pueden agregar cantidades negativas o iguales a cero.");
        }
        this.stock = this.stock + cantidad;
    }

    public void agregarStock(int cajas, int unidadesPorCaja) {
        if (cajas <= 0 || unidadesPorCaja <= 0) {
            throw new IllegalArgumentException("Las cajas y unidades por caja deben ser mayores que cero.");
        }
        agregarStock(cajas * unidadesPorCaja);
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor que cero.");
        }
        if (cantidad > this.stock) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para " + nombre + " (" + codigo + "). Disponible: " + stock + ", solicitado: " + cantidad
            );
        }
        this.stock = this.stock - cantidad;
    }

    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    public abstract String getTipo();

    public double getPrecioFinal() {
        return calcularPrecio();
    }

    public String getDescripcion() {
        return obtenerDescripcion();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (Stock: " + stock + ")";
    }
}
