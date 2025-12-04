package tec.bolivar.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tec.bolivar.model.Cliente;
import tec.bolivar.model.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // Buscar pedidos por fecha exacta (incluye hora)
    List<Pedido> findByFecha(LocalDateTime fecha);

    // Buscar pedidos con total exacto
    List<Pedido> findByTotal(BigDecimal total);

    // Buscar pedidos de un cliente por ID o entidad
    List<Pedido> findByCliente_Id(Integer clienteId);
    List<Pedido> findByCliente(Cliente cliente);

    // Buscar pedidos entre fechas/horas
    List<Pedido> findByFechaBetween(LocalDateTime desde, LocalDateTime hasta);

    // Buscar pedidos por rango de totales
    List<Pedido> findByTotalBetween(BigDecimal minimo, BigDecimal maximo);

    // Buscar pedidos de un cliente dentro de un rango de fechas
    List<Pedido> findByCliente_IdAndFechaBetween(Integer clienteId,
                                                 LocalDateTime desde,
                                                 LocalDateTime hasta);

    // === NUEVO: relación con Reserva ===

    // ¿Existe pedido para la reserva dada?
    boolean existsByReserva_IdReserva(Integer idReserva);

    // Recuperar pedido por id de reserva
    Optional<Pedido> findByReserva_IdReserva(Integer idReserva);


    // === NUEVO: filtros por mesero (Empleado.clave) ===

    // Todos los pedidos de un mesero (empleado) por su clave (username)
    List<Pedido> findByEmpleado_Clave(String clave);

    // Pedidos de un mesero en un rango de fechas
    List<Pedido> findByEmpleado_ClaveAndFechaBetween(String clave,
                                                      LocalDateTime desde,
                                                      LocalDateTime hasta);
}
