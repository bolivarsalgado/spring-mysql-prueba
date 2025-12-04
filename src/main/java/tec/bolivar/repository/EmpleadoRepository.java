package tec.bolivar.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tec.bolivar.model.Empleado;
import tec.bolivar.model.Puesto;
import java.util.List;

@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, String> {

    // Buscar por puesto exacto
    List<Empleado> findByPuesto(Puesto puesto);

    // Buscar por coincidencia parcial en el nombre
    List<Empleado> findByNombreCompletoContainingIgnoreCase(String nombre);

    // Búsqueda combinada (nombre + puesto)
    @Query("""
           SELECT e FROM Empleado e
           WHERE (:puesto IS NULL OR e.puesto = :puesto)
             AND (:nombre IS NULL OR LOWER(e.nombreCompleto) LIKE LOWER(CONCAT('%', :nombre, '%')))
           """)
    List<Empleado> buscarPorNombreYPuesto(
            @Param("nombre") String nombre,
            @Param("puesto") Puesto puesto
    );
}
