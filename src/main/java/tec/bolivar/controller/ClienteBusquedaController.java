package tec.bolivar.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import tec.bolivar.model.Cliente;
import tec.bolivar.service.IClienteBusquedaService;

@Controller
@RequestMapping("/clientes/busquedas")
public class ClienteBusquedaController {

    private final IClienteBusquedaService service;

    public ClienteBusquedaController(IClienteBusquedaService service) {
        this.service = service;
    }

    @GetMapping
    public String vistaBusquedas(Model model) {
        model.addAttribute("clientes", List.of());
        model.addAttribute("msg", "Usa los filtros para realizar una búsqueda.");
        return "BusquedasCliente";
    }

    @GetMapping("/nombre-exacto")
    public String porNombreExacto(@RequestParam String nombre, Model model) {
        var nombreTrim = nombre == null ? "" : nombre.trim();
        var clientes = service.buscarPorNombreExacto(nombreTrim).map(List::of).orElse(List.of());
        model.addAttribute("clientes", clientes);
        model.addAttribute("msg", "Nombre exacto: " + nombreTrim);
        return "BusquedasCliente";
    }

    @GetMapping("/nombre-contiene")
    public String porNombreContiene(@RequestParam String q, Model model) {
        var query = q == null ? "" : q.trim();
        model.addAttribute("clientes", service.buscarPorNombreContiene(query));
        model.addAttribute("msg", "Nombre que contiene: " + query);
        return "BusquedasCliente";
    }

    @GetMapping("/email-exacto")
    public String porEmailExacto(@RequestParam String email, Model model) {
        var mail = email == null ? "" : email.trim();
        var clientes = service.buscarPorEmailExacto(mail).map(List::of).orElse(List.of());
        model.addAttribute("clientes", clientes);
        model.addAttribute("msg", "Email exacto: " + mail);
        return "BusquedasCliente";
    }

    @GetMapping("/gmail")
    public String soloGmail(Model model) {
        model.addAttribute("clientes", service.buscarPorDominioEmail("@gmail.com"));
        model.addAttribute("msg", "Emails que terminan en @gmail.com");
        return "BusquedasCliente";
    }

    @GetMapping("/credito-entre")
    public String creditoEntre(@RequestParam double min, @RequestParam double max, Model model) {
        if (min > max) {
            model.addAttribute("clientes", List.of());
            model.addAttribute("msg", "Rango inválido: min no puede ser mayor que max.");
            return "BusquedasCliente";
        }
        model.addAttribute("clientes", service.buscarPorRangoCredito(min, max));
        model.addAttribute("msg", "Crédito entre " + min + " y " + max);
        return "BusquedasCliente";
    }


    @GetMapping("/credito-mayor")
    public String creditoMayor(@RequestParam double monto, Model model) {
        model.addAttribute("clientes", service.buscarCreditoMayorA(monto));
        model.addAttribute("msg", "Crédito mayor a " + monto);
        return "BusquedasCliente";
    }

    @GetMapping("/destacados")
    public String destacados(Model model) {
        model.addAttribute("clientes", service.buscarDestacados());
        model.addAttribute("msg", "Clientes destacados (=1)");
        return "BusquedasCliente";
    }

    @GetMapping("/nombre-y-credito")
    public String nombreYCredito(@RequestParam String nombre, @RequestParam double credito, Model model) {
        var nom = nombre == null ? "" : nombre.trim();
        model.addAttribute("clientes", service.buscarPorNombreYCreditoMayor(nom, credito));
        model.addAttribute("msg", "Nombre = " + nom + " y crédito > " + credito);
        return "BusquedasCliente";
    }

    @GetMapping("/sin-imagen")
    public String sinImagen(Model model) {
        model.addAttribute("clientes", service.buscarSinImagen());
        model.addAttribute("msg", "Clientes con fotocliente = no_imagen.jpg");
        return "BusquedasCliente";
    }

    @GetMapping("/destacados-credito")
    public String destacadosCredito(@RequestParam double credito, Model model) {
        model.addAttribute("clientes", service.buscarDestacadosConCreditoMayor(credito));
        model.addAttribute("msg", "Destacados con crédito > " + credito);
        return "BusquedasCliente";
    }

    @GetMapping("/top5")
    public String top5(Model model) {
        model.addAttribute("clientes", service.top5PorCredito());
        model.addAttribute("msg", "Top 5 por mayor crédito");
        return "BusquedasCliente";
    }
}
