package tec.bolivar.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tec.bolivar.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    // 1️ Buscar cliente por nombre exacto
    Optional<Cliente> findByNombre(String nombre);

    // 2️ Buscar clientes cuyo nombre contenga una cadena específica
    List<Cliente> findByNombreContaining(String cadena);

    // 3️ Buscar cliente por email exacto
    Optional<Cliente> findByEmail(String email);

    // 4️ Buscar clientes cuyo email termine con "@gmail.com"
    List<Cliente> findByEmailEndingWith(String dominio);

    // 5️ Buscar clientes cuyo crédito esté entre dos valores
    List<Cliente> findByCreditoBetween(double min, double max);

    // 6️ Buscar clientes con crédito mayor a un monto
    List<Cliente> findByCreditoGreaterThan(double monto);

    // 7️ Buscar clientes destacados (destacado = 1)
    List<Cliente> findByDestacado(Integer destacado);

    // 8️ Buscar clientes por nombre y con crédito mayor a cierto valor
    List<Cliente> findByNombreAndCreditoGreaterThan(String nombre, double credito);

    // 9️ Buscar clientes cuya foto sea "no_imagen.jpg"
    List<Cliente> findByFotocliente(String fotocliente);

    //  Buscar clientes destacados con crédito mayor a cierto valor
    List<Cliente> findByDestacadoAndCreditoGreaterThan(Integer destacado, double credito);

    // 1️1️ Obtener los 5 clientes con mayor crédito
    List<Cliente> findTop5ByOrderByCreditoDesc();
    
    // campo "username" en tu entidad Cliente
    Optional<Cliente> findByUsername(String username);
}
