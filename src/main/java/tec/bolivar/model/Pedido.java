package tec.bolivar.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(
    name = "pedidos",
    uniqueConstraints = @UniqueConstraint(name = "uk_pedido_reserva", columnNames = "reserva_id")
)
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPedido;

    @Column(nullable = false)
    private LocalDateTime fecha;

    // Dinero con BigDecimal (DECIMAL(12,2) recomendado en BD)
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal total;

    // ---- Relaciones ----
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idCliente", nullable = false,
            foreignKey = @ForeignKey(name = "fk_pedidos_cliente"))
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false,
            foreignKey = @ForeignKey(name = "fk_pedido_empleado"))
    private Empleado empleado;

    /**
     * DEPRECATED: si aún existe la columna idProducto, se deja por compatibilidad.
     * Idealmente eliminar y usar DetallePedido.
     */
    @Deprecated
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "idProducto")
    private Producto producto;

    // ---- Nueva relación con Reserva ----
    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
        name = "reserva_id",
        unique = true,
        foreignKey = @ForeignKey(name = "fk_pedido_reserva")
    )
    private Reserva reserva;

    // ---- Callbacks ----
    @PrePersist
    public void prePersist() {
        if (fecha == null) fecha = LocalDateTime.now();
        if (total == null) total = BigDecimal.ZERO;
    }

    // ---- Getters/Setters ----
    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }

    @Deprecated
    public Producto getProducto() { return producto; }
    @Deprecated
    public void setProducto(Producto producto) { this.producto = producto; }

    public Reserva getReserva() { return reserva; }
    public void setReserva(Reserva reserva) { this.reserva = reserva; }

    @Override
    public String toString() {
        return "Pedido[idPedido=" + idPedido +
               ", fecha=" + fecha +
               ", total=" + total +
               ", cliente=" + (cliente != null ? cliente.getId() : null) +
               ", empleado=" + (empleado != null ? empleado.getClave() : null) +
               ", producto=" + (producto != null ? producto.getId() : null) +
               ", reserva=" + (reserva != null ? reserva.getIdReserva() : null) + "]";
    }

	
}
