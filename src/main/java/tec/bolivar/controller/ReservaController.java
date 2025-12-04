package tec.bolivar.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tec.bolivar.model.Cliente;
import tec.bolivar.model.Mesa;
import tec.bolivar.model.Reserva;
import tec.bolivar.service.IClienteService;
import tec.bolivar.service.IMesaService;
import tec.bolivar.service.IReservaService;

@Controller
public class ReservaController {

    @Autowired private IReservaService reservaService;
    @Autowired private IClienteService clienteService;
    @Autowired private IMesaService mesaService;

    /** Zona horaria principal del sistema (México) */
    private static final ZoneId MX_ZONE = ZoneId.of("America/Mexico_City");

    /** Pobla los <select> del formulario (solo backoffice) */
    @ModelAttribute("clientes")
    public List<Cliente> cargarClientes() {
        return clienteService.buscarTodosCliente();
    }

    @ModelAttribute("mesas")
    public List<Mesa> cargarMesas() {
        return mesaService.buscarTodosMesa();
    }

    // ================= LISTA (BACKOFFICE) =================
    @GetMapping("/reservas")
    public String listar(
            @RequestParam(name = "idMesa", required = false) Integer idMesa,
            @RequestParam(name = "fechaInicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(name = "fechaFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(name = "capacidadMin", required = false) Integer capacidadMin,
            @RequestParam(name = "estatus", required = false) String estatus,
            Model model) {

        List<Reserva> reservas;

        if (idMesa != null) {
            reservas = reservaService.buscarPorMesa(idMesa);
        } else if (estatus != null && !estatus.isBlank()) {
            reservas = reservaService.buscarPorEstatus(estatus);
        } else if (fechaInicio != null && fechaFin != null && capacidadMin != null) {
            reservas = reservaService.buscarPorFechaYCapacidad(fechaInicio, fechaFin, capacidadMin);
        } else if (fechaInicio != null && fechaFin != null) {
            reservas = reservaService.buscarPorRangoFechas(fechaInicio, fechaFin);
        } else {
            reservas = reservaService.buscarTodas();
        }

        model.addAttribute("reservas", reservas);
        model.addAttribute("filtroIdMesa", idMesa);
        model.addAttribute("filtroInicio", fechaInicio);
        model.addAttribute("filtroFin", fechaFin);
        model.addAttribute("filtroCapacidadMin", capacidadMin);
        model.addAttribute("filtroEstatus", estatus);
        model.addAttribute("active", "reservas");

        return "reservas/lista";
    }

    // ============== FORM CREAR (BACKOFFICE) ==============
    @GetMapping("/reservas/nueva")
    public String nueva(Model model) {
        Reserva r = new Reserva();
        r.setEstatus("PENDIENTE"); // por defecto
        r.setFecha(LocalDate.now(MX_ZONE));
        r.setHora(LocalTime.now(MX_ZONE).withSecond(0).withNano(0));

        model.addAttribute("reserva", r);
        model.addAttribute("active", "reservas");
        return "reservas/form";
    }

    // ============== FORM EDITAR (BACKOFFICE) ==============
    @GetMapping("/reservas/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Reserva r = reservaService.buscarPorId(id);
        if (r == null) {
            ra.addFlashAttribute("error", "La reserva no existe.");
            return "redirect:/reservas";
        }
        model.addAttribute("reserva", r);
        model.addAttribute("active", "reservas");
        return "reservas/form";
    }

    // ================= GUARDAR (BACKOFFICE) =================
    @PostMapping("/reservas/guardar")
    public String guardar(@ModelAttribute("reserva") Reserva reserva, RedirectAttributes ra) {

        // Rehidratar relaciones desde IDs
        Integer idCliente = (reserva.getCliente() != null) ? reserva.getCliente().getId()      : null;
        Integer idMesa    = (reserva.getMesa()    != null) ? reserva.getMesa().getIdMesa()    : null;

        reserva.setCliente(idCliente != null ? clienteService.buscarPorIdCliente(idCliente) : null);
        reserva.setMesa(idMesa != null ? mesaService.buscarPorIdMesa(idMesa) : null);

        // Defaults con zona horaria MX
        if (reserva.getFecha() == null) {
            reserva.setFecha(LocalDate.now(MX_ZONE));
        }
        if (reserva.getHora() == null) {
            reserva.setHora(LocalTime.now(MX_ZONE).withSecond(0).withNano(0));
        }
        if (reserva.getEstatus() == null || reserva.getEstatus().isBlank()) {
            reserva.setEstatus("PENDIENTE");
        }

        boolean esNueva = (reserva.getIdReserva() == null);
        reservaService.guardarReserva(reserva);

        ra.addFlashAttribute("ok", esNueva ? "Reserva creada en estado PENDIENTE." : "Reserva actualizada.");
        return "redirect:/reservas";
    }

    // ================= CONFIRMAR (BACKOFFICE) =================
    @PostMapping("/reservas/{id}/confirmar")
    public String confirmar(@PathVariable Integer id, RedirectAttributes ra) {
        Reserva r = reservaService.buscarPorId(id);
        if (r == null) {
            ra.addFlashAttribute("error", "La reserva no existe.");
            return "redirect:/reservas";
        }
        if (!"CONFIRMADA".equalsIgnoreCase(r.getEstatus())) {
            reservaService.confirmar(id); // cambia estatus a CONFIRMADA
            ra.addFlashAttribute("ok", "Reserva confirmada.");
        } else {
            ra.addFlashAttribute("info", "La reserva ya estaba confirmada.");
        }
        return "redirect:/reservas";
    }

    // ================= FINALIZAR (BACKOFFICE) =================
    @PostMapping("/reservas/{id}/finalizar")
    public String finalizar(@PathVariable Integer id, RedirectAttributes ra) {
        Reserva r = reservaService.buscarPorId(id);
        if (r == null) {
            ra.addFlashAttribute("error", "La reserva no existe.");
            return "redirect:/reservas";
        }
        if (!"FINALIZADA".equalsIgnoreCase(r.getEstatus())) {
            reservaService.finalizar(id); // cambia estatus a FINALIZADA
            ra.addFlashAttribute("ok", "Reserva finalizada.");
        } else {
            ra.addFlashAttribute("info", "La reserva ya estaba finalizada.");
        }
        return "redirect:/reservas";
    }

    // ================= ELIMINAR (BACKOFFICE) =================
    @GetMapping("/reservas/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        Reserva r = reservaService.buscarPorId(id);
        if (r == null) {
            ra.addFlashAttribute("error", "La reserva no existe.");
        } else {
            reservaService.eliminarReserva(id);
            ra.addFlashAttribute("ok", "Reserva eliminada.");
        }
        return "redirect:/reservas";
    }

    // ==================== APIs JSON (BACKOFFICE / DASHBOARD) ====================

    // Confirmadas HOY (según zona America/Mexico_City)
    @GetMapping("/api/reservas/confirmadas/hoy")
    @ResponseBody
    public List<Reserva> apiConfirmadasHoy() {
        LocalDate hoy = LocalDate.now(MX_ZONE);
        return reservaService.buscarPorFechaYEstatus(hoy, "CONFIRMADA");
    }

    // Confirmadas por fecha (?fecha=YYYY-MM-DD). Si no mandas, usa HOY
    @GetMapping("/api/reservas/confirmadas")
    @ResponseBody
    public List<Reserva> apiConfirmadasPorFecha(
            @RequestParam(name = "fecha", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        LocalDate f = (fecha != null) ? fecha : LocalDate.now(MX_ZONE);
        return reservaService.buscarPorFechaYEstatus(f, "CONFIRMADA");
    }
}
