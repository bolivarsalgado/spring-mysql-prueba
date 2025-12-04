package tec.bolivar.model;

import jakarta.persistence.*;

@Entity
@Table(name="cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer Id;

    private String nombre;
    private String apellidos;
    private String email;
    private double credito;
    private String telefono;
    private Integer destacado;
    private String fotocliente = "logo2";

    /**
     * Nuevo campo: username del sistema (DEBE coincidir
     * con el username de la tabla `usuario` para ese cliente).
     */
    @Column(length = 100)
    private String username;

    // ============ GETTERS & SETTERS ============

    public Integer getId() {
        return Id;
    }
    public void setId(Integer id) {
        Id = id;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public double getCredito() {
        return credito;
    }
    public void setCredito(double credito) {
        this.credito = credito;
    }

    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Integer getDestacado() {
        return destacado;
    }
    public void setDestacado(Integer destacado) {
        this.destacado = destacado;
    }

    public String getFotocliente() {
        return fotocliente;
    }
    public void setFotocliente(String fotocliente) {
        this.fotocliente = fotocliente;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "Cliente [Id=" + Id +
                ", nombre=" + nombre +
                ", apellidos=" + apellidos +
                ", email=" + email +
                ", credito=" + credito +
                ", telefono=" + telefono +
                ", destacado=" + destacado +
                ", fotocliente=" + fotocliente +
                ", username=" + username +
                "]";
    }
}
