package cl.duoc.embotelladora.modelo;

public class DetalleDespacho {

    private int id;
    private Producto producto;
    private int cantidad;
    private double precioUnitario;

    public DetalleDespacho(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto del detalle no puede ser nulo.");
        }
        this.producto = producto;
        setCantidad(cantidad);
        this.precioUnitario = producto.calcularPrecio();
    }

    public DetalleDespacho(int id, Producto producto, int cantidad, double precioUnitario) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto del detalle no puede ser nulo.");
        }
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario del detalle debe ser mayor que cero.");
        }
        this.id = id;
        this.producto = producto;
        setCantidad(cantidad);
        this.precioUnitario = precioUnitario;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto del detalle no puede ser nulo.");
        }
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        validarCantidad();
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

    public void validarCantidad() {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del detalle debe ser mayor que cero.");
        }
    }

    public double calcularSubtotal() {
        return cantidad * precioUnitario;
    }

    public String getCodigoProducto() {
        return producto.getCodigo();
    }

    public String getNombreProducto() {
        return producto.getNombre();
    }

    public double getSubtotal() {
        return calcularSubtotal();
    }
}
