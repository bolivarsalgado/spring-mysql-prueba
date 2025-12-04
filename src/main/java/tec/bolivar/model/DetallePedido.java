package tec.bolivar.model;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "detalle_pedido")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idDetalle;

    private Integer cantidad;

    // Relaciones manejadas manualmente por ahora (sin @ManyToOne)
    private Integer idPedido;
    private Integer idProducto;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal precioUnitario;

    // ----- Getters y Setters -----
    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    @Override
    public String toString() {
        return "DetallePedido [idDetalle=" + idDetalle +
               ", cantidad=" + cantidad +
               ", idPedido=" + idPedido +
               ", idProducto=" + idProducto +
               ", precioUnitario=" + precioUnitario + "]";
    }
}
