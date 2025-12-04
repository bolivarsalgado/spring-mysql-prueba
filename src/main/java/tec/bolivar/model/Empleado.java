package tec.bolivar.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "empleado")
public class Empleado implements Serializable {

    private static final long serialVersionUID = 1L;

    // ========== ID ==========
    @Id
    @Column(name = "clave", nullable = false, length = 20)
    private String clave;  // Clave primaria (PK)

    // ========== CAMPOS ==========
    @Column(name = "nombre_completo", nullable = false, length = 100)
    private String nombreCompleto;

    @Enumerated(EnumType.STRING)
    @Column(name = "puesto", nullable = false, length = 50)
    private Puesto puesto;   // Enum con valores fijos: COCINERO, MESERO, RECEPCIONISTA

    // ========== CONSTRUCTORES ==========
    public Empleado() {}

    public Empleado(String clave, String nombreCompleto, Puesto puesto) {
        this.clave = clave;
        this.nombreCompleto = nombreCompleto;
        this.puesto = puesto;
    }

    // ========== GETTERS Y SETTERS ==========
    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public Puesto getPuesto() {
        return puesto;
    }

    public void setPuesto(Puesto puesto) {
        this.puesto = puesto;
    }

    // ========== MÉTODOS AUXILIARES ==========
    @Override
    public String toString() {
        return "Empleado{" +
                "clave='" + clave + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", puesto=" + puesto +
                '}';
    }
}
