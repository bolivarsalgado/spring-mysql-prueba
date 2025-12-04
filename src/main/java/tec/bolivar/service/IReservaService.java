package tec.bolivar.service;

import java.time.LocalDate;
import java.util.List;
import tec.bolivar.model.Reserva;

public interface IReservaService {

    Reserva guardarReserva(Reserva reserva);
    void eliminarReserva(Integer idReserva);

    List<Reserva> buscarTodas();
    Reserva buscarPorId(Integer idReserva);

    List<Reserva> buscarPorFecha(LocalDate fecha);
    List<Reserva> buscarPorCliente(Integer idCliente);
    List<Reserva> buscarPorMesa(Integer idMesa);
    List<Reserva> buscarPorEstatus(String estatus);

    // ✅ NUEVO: por fecha y estatus (p.ej. hoy + CONFIRMADA)
    List<Reserva> buscarPorFechaYEstatus(LocalDate fecha, String estatus);

    // 🔎 Búsquedas existentes
    List<Reserva> buscarPorRangoFechas(LocalDate inicio, LocalDate fin);
    List<Reserva> buscarPorFechaYCapacidad(LocalDate inicio, LocalDate fin, Integer capacidadMinima);

    // 🔁 Cambios de estatus
    void confirmar(Integer idReserva);         // estatus -> CONFIRMADA
    void finalizar(Integer idReserva);         // estatus -> FINALIZADA
    void confirmarReserva(Integer idReserva);  // alias de confirmar
}
