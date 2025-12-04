package tec.bolivar.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tec.bolivar.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    // 🔹 Buscar por fecha exacta
    List<Reserva> findByFecha(LocalDate fecha);

    // 🔹 Buscar por cliente
    List<Reserva> findByCliente_Id(Integer idCliente);

    // 🔹 Buscar por mesa
    List<Reserva> findByMesa_IdMesa(Integer idMesa);

    // 🔹 Buscar por estatus
    List<Reserva> findByEstatus(String estatus);

    // ✅ NUEVO: Confirmadas por fecha (para “reservas de hoy”)
    List<Reserva> findByFechaAndEstatus(LocalDate fecha, String estatus);
    // (opcional) Variante insensitive:
    // List<Reserva> findByFechaAndEstatusIgnoreCase(LocalDate fecha, String estatus);

    // 🔍 Buscar por rango de fechas
    @Query("SELECT r FROM Reserva r WHERE r.fecha BETWEEN :inicio AND :fin")
    List<Reserva> findByRangoFechas(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);

    // 🔍 Buscar por rango de fechas y capacidad mínima de la mesa
    @Query("""
           SELECT r FROM Reserva r
           WHERE r.fecha BETWEEN :inicio AND :fin
             AND r.mesa.capacidad >= :capacidad
           """)
    List<Reserva> findByFechaAndCapacidad(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin,
            @Param("capacidad") Integer capacidad);
}
