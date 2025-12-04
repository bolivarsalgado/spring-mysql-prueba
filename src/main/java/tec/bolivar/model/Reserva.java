package tec.bolivar.model;

import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.persistence.*;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idReserva;

    @Column(nullable = false)
    private Integer idServicio;

    @Column(length = 20, nullable = false)
    private String estatus; // "PENDIENTE", "CONFIRMADA", etc.

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idCliente", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reserva_cliente"))
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idMesa", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reserva_mesa"))
    private Mesa mesa;

    /** Asigna PENDIENTE si no viene nada */
    @PrePersist
    public void prePersist() {
        if (estatus == null || estatus.isBlank()) {
            estatus = "PENDIENTE";
        }
    }

    // getters/setters/toString...



    // ================= GETTERS & SETTERS =================
    public Integer getIdReserva() { return idReserva; }
    public void setIdReserva(Integer idReserva) { this.idReserva = idReserva; }

    public Integer getIdServicio() { return idServicio; }
    public void setIdServicio(Integer idServicio) { this.idServicio = idServicio; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Mesa getMesa() { return mesa; }
    public void setMesa(Mesa mesa) { this.mesa = mesa; }

    @Override
    public String toString() {
        return "Reserva{" +
                "idReserva=" + idReserva +
                ", idServicio=" + idServicio +
                ", estatus='" + estatus + '\'' +
                ", fecha=" + fecha +
                ", hora=" + hora +
                ", cliente=" + (cliente != null ? cliente.getId() : null) +
                ", mesa=" + (mesa != null ? mesa.getIdMesa() : null) +
                '}';
    }
}
