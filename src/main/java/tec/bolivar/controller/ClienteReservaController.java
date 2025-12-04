package tec.bolivar.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import tec.bolivar.model.Cliente;
import tec.bolivar.model.Reserva;
import tec.bolivar.service.IClienteService;
import tec.bolivar.service.IReservaService;
import tec.bolivar.service.IMesaService;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ClienteReservaController {

    private final IReservaService reservaService;
    private final IClienteService clienteService;
    private final IMesaService mesaService;

    public ClienteReservaController(IReservaService reservaService,
                                    IClienteService clienteService,
                                    IMesaService mesaService) {
        this.reservaService = reservaService;
        this.clienteService = clienteService;
        this.mesaService = mesaService;
    }

    // 📌 LISTA DE RESERVAS DEL CLIENTE
    @GetMapping("/cliente/reservas")
    public String reservasCliente(Model model, Authentication auth) {

        String username = auth.getName();

        List<Reserva> todas = reservaService.buscarTodas();

        List<Reserva> propias = todas.stream()
                .filter(r -> r.getCliente() != null
                        && r.getCliente().getUsername() != null
                        && r.getCliente().getUsername().equalsIgnoreCase(username))
                .toList();

        model.addAttribute("reservas", propias);
        model.addAttribute("esCliente", true);

        return "reservas/lista";
    }

    // 📌 FORMULARIO: NUEVA RESERVA PARA EL CLIENTE LOGUEADO
    @GetMapping("/cliente/reservas/crear")
    public String mostrarFormularioCrear(Model model, Authentication auth) {

        String username = auth.getName();

        // 1) Buscar el cliente por username
        Cliente cliente = clienteService.buscarPorUsername(username);
        if (cliente == null) {
            // por si algo raro pasa
            return "redirect:/cliente/reservas?errorCliente";
        }

        // 2) Crear la reserva y asignar cliente
        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);          // 🔴 esto evita el null null
        reserva.setFecha(LocalDate.now());
        reserva.setEstatus("PENDIENTE");

        // 3) Poblar modelo
        model.addAttribute("reserva", reserva);
        model.addAttribute("esCliente", true);
        model.addAttribute("mesas", mesaService.buscarTodosMesa()); // 👈 usa tu servicio

        return "reservas/form"; // tu HTML
    }

    // 📌 GUARDAR RESERVA DEL CLIENTE
    @PostMapping("/cliente/reservas/guardar")
    public String guardarReservaCliente(@ModelAttribute("reserva") Reserva reserva,
                                        Authentication auth) {

        // reforzamos que se guarde con el cliente logueado
        String username = auth.getName();
        Cliente cliente = clienteService.buscarPorUsername(username);
        reserva.setCliente(cliente);

        reservaService.guardarReserva(reserva);

        return "redirect:/cliente/reservas";
    }
}
