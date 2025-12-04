package tec.bolivar.model;

import jakarta.persistence.*;

@Entity
@Table(name = "producto") // <-- cambia si tu tabla se llama distinto
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id") // <-- si tu columna en BD es "Id"
    private Integer Id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "precio")
    private double precio;

    // Si 'tipo' es numérico en tu BD:
    @Column(name = "tipo")
    private Integer tipo;

    @Column(name = "fotoProducto")
    private String fotoProducto = "foto.png";

    // Getters / Setters tal como los tienes
    public Integer getId() { return Id; }
    public void setId(Integer id) { Id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public Integer getTipo() { return tipo; }
    public void setTipo(Integer tipo) { this.tipo = tipo; }
    public String getFotoProducto() { return fotoProducto; }
    public void setFotoProducto(String fotoProducto) { this.fotoProducto = fotoProducto; }

    @Override
    public String toString() {
        return "Producto [Id=" + Id + ", nombre=" + nombre + ", descripcion=" + descripcion +
               ", precio=" + precio + ", tipo=" + tipo + ", fotoProducto=" + fotoProducto + "]";
    }
}
