package tec.bolivar.service.jpa;

import java.time.LocalDate;
import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tec.bolivar.model.Reserva;
import tec.bolivar.repository.ReservaRepository;
import tec.bolivar.service.IReservaService;

@Service
@Primary
public class ReservaServiceJpa implements IReservaService {

    private final ReservaRepository reservaRepo;

    public ReservaServiceJpa(ReservaRepository reservaRepo) {
        this.reservaRepo = reservaRepo;
    }

    // ---------------- CRUD básicos ----------------
    @Override
    @Transactional
    public Reserva guardarReserva(Reserva reserva) {
        return reservaRepo.save(reserva);
    }

    @Override
    @Transactional
    public void eliminarReserva(Integer idReserva) {
        if (idReserva != null) reservaRepo.deleteById(idReserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarTodas() {
        return reservaRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva buscarPorId(Integer idReserva) {
        if (idReserva == null) return null;
        return reservaRepo.findById(idReserva).orElse(null);
    }

    // ---------------- Búsquedas existentes ----------------
    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorFecha(LocalDate fecha) {
        if (fecha == null) return List.of();
        return reservaRepo.findByFecha(fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorCliente(Integer idCliente) {
        if (idCliente == null) return List.of();
        return reservaRepo.findByCliente_Id(idCliente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorMesa(Integer idMesa) {
        if (idMesa == null) return List.of();
        return reservaRepo.findByMesa_IdMesa(idMesa);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorEstatus(String estatus) {
        if (estatus == null || estatus.isBlank()) return List.of();
        return reservaRepo.findByEstatus(estatus);
    }

    // ---------------- NUEVO: por fecha y estatus ----------------
    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorFechaYEstatus(LocalDate fecha, String estatus) {
        if (fecha == null || estatus == null || estatus.isBlank()) return List.of();
        return reservaRepo.findByFechaAndEstatus(fecha, estatus);
    }

    // ---------------- Búsquedas personalizadas ----------------
    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorRangoFechas(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null) return List.of();
        return reservaRepo.findByRangoFechas(inicio, fin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> buscarPorFechaYCapacidad(LocalDate inicio, LocalDate fin, Integer capacidadMinima) {
        if (inicio == null || fin == null || capacidadMinima == null) return List.of();
        return reservaRepo.findByFechaAndCapacidad(inicio, fin, capacidadMinima);
    }

    // ---------------- Cambios de estatus ----------------
    @Override
    @Transactional
    public void confirmar(Integer idReserva) {
        actualizarEstatus(idReserva, "CONFIRMADA");
    }

    @Override
    @Transactional
    public void finalizar(Integer idReserva) {
        actualizarEstatus(idReserva, "FINALIZADA");
    }

    @Override
    @Transactional
    public void confirmarReserva(Integer idReserva) {
        confirmar(idReserva); // alias
    }

    // ---------------- Helper interno ----------------
    private void actualizarEstatus(Integer idReserva, String nuevoEstatus) {
        if (idReserva == null || nuevoEstatus == null || nuevoEstatus.isBlank()) return;
        reservaRepo.findById(idReserva).ifPresent(r -> {
            r.setEstatus(nuevoEstatus);
            reservaRepo.save(r);
        });
    }
}
