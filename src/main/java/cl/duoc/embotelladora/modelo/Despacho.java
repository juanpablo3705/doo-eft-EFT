package cl.duoc.embotelladora.modelo;

import java.util.ArrayList;
import java.util.List;

public class Despacho {

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_CONFIRMADO = "CONFIRMADO";
    public static final String ESTADO_CANCELADO = "CANCELADO";

    private String numeroDespacho;
    private String fecha;
    private Cliente cliente;
    private final ArrayList<DetalleDespacho> detalles;
    private String estado;

    public Despacho(String numeroDespacho, String fecha, Cliente cliente) {
        this(numeroDespacho, fecha, cliente, ESTADO_PENDIENTE);
    }

    public Despacho(String numeroDespacho, String fecha, Cliente cliente, String estado) {
        setNumeroDespacho(numeroDespacho);
        setFecha(fecha);
        setCliente(cliente);
        this.detalles = new ArrayList<>();
        setEstado(estado);
    }

    public String getNumeroDespacho() {
        return numeroDespacho;
    }

    public void setNumeroDespacho(String numeroDespacho) {
        if (numeroDespacho == null || numeroDespacho.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de despacho no puede estar vacío.");
        }
        this.numeroDespacho = numeroDespacho.trim().toUpperCase();
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        if (fecha == null || fecha.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha del despacho no puede estar vacía.");
        }
        this.fecha = fecha.trim();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El despacho debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    public List<DetalleDespacho> getDetalles() {
        return detalles;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado del despacho no puede estar vacío.");
        }
        String texto = estado.trim().toUpperCase();
        if (!texto.equals(ESTADO_PENDIENTE)
                && !texto.equals(ESTADO_CONFIRMADO)
                && !texto.equals(ESTADO_CANCELADO)) {
            throw new IllegalArgumentException("Estado de despacho no válido.");
        }
        this.estado = texto;
    }

    public DetalleDespacho agregarDetalle(Producto producto, int cantidad) {
        if (estado.equals(ESTADO_CONFIRMADO)) {
            throw new IllegalArgumentException("Un despacho confirmado no puede modificarse.");
        }
        if (estado.equals(ESTADO_CANCELADO)) {
            throw new IllegalArgumentException("Un despacho cancelado no puede modificarse.");
        }
        if (producto == null) {
            throw new IllegalArgumentException("Debe seleccionar un producto válido.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a despachar debe ser mayor que cero.");
        }

        for (DetalleDespacho existente : detalles) {
            if (existente.getProducto().getCodigo().equals(producto.getCodigo())) {
                existente.setCantidad(existente.getCantidad() + cantidad);
                return existente;
            }
        }

        DetalleDespacho nuevoDetalle = new DetalleDespacho(producto, cantidad);
        detalles.add(nuevoDetalle);
        return nuevoDetalle;
    }

    public void agregarDetalle(DetalleDespacho detalle) {
        if (detalle != null) {
            this.detalles.add(detalle);
        }
    }

    public double calcularTotal() {
        double total = 0;
        for (DetalleDespacho detalle : detalles) {
            total = total + detalle.calcularSubtotal();
        }
        return total;
    }

    public int calcularTotalUnidades() {
        int totalUnidades = 0;
        for (DetalleDespacho detalle : detalles) {
            totalUnidades = totalUnidades + detalle.getCantidad();
        }
        return totalUnidades;
    }

    public void confirmarDespacho() {
        if (estado.equals(ESTADO_CANCELADO)) {
            throw new IllegalArgumentException("Un despacho cancelado no puede volver a confirmarse.");
        }
        if (estado.equals(ESTADO_CONFIRMADO)) {
            throw new IllegalArgumentException("El despacho ya se encuentra confirmado.");
        }
        if (detalles.isEmpty()) {
            throw new IllegalArgumentException("Un despacho debe contener al menos un producto.");
        }

        for (DetalleDespacho detalle : detalles) {
            Producto producto = detalle.getProducto();
            if (producto.getStock() < detalle.getCantidad()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para " + producto.getNombre() + " (" + producto.getCodigo()
                                + "). Disponible: " + producto.getStock() + ", solicitado: " + detalle.getCantidad()
                                + ". El despacho permanece pendiente sin descontar unidades."
                );
            }
        }

        for (DetalleDespacho detalle : detalles) {
            detalle.getProducto().descontarStock(detalle.getCantidad());
        }

        this.estado = ESTADO_CONFIRMADO;
    }

    public void cancelarDespacho() {
        if (estado.equals(ESTADO_CONFIRMADO)) {
            throw new IllegalArgumentException("Un despacho confirmado no puede modificarse ni cancelarse.");
        }
        if (estado.equals(ESTADO_CANCELADO)) {
            throw new IllegalArgumentException("El despacho ya se encuentra cancelado.");
        }
        this.estado = ESTADO_CANCELADO;
    }

    public String getNombreCliente() {
        if (cliente == null) {
            return "";
        }
        return cliente.getNombre();
    }

    public int getTotalUnidades() {
        return calcularTotalUnidades();
    }

    public double getTotal() {
        return calcularTotal();
    }
}
