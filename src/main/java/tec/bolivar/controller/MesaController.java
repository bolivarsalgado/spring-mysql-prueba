package tec.bolivar.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import tec.bolivar.model.Mesa;
import tec.bolivar.service.IMesaService;

@Controller
public class MesaController {

    private final IMesaService mesaService;

    public MesaController(IMesaService mesaService) {
        this.mesaService = mesaService;
    }

    // LISTA
    @GetMapping("/mesas")
    public String listarMesas(Model model,
                              @RequestParam(required = false) String q,
                              @RequestParam(required = false) Integer minCap) {

        List<Mesa> lista;
        if (q != null && !q.isBlank()) {
            lista = mesaService.buscarPorUbicacion(q);
        } else if (minCap != null) {
            lista = mesaService.buscarPorCapacidad(minCap);
        } else {
            lista = mesaService.buscarTodosMesa();
        }

        model.addAttribute("mesaLista", lista);
        return "mesa/listaMesa"; // crea esta vista
    }

    // FORM CREAR/EDITAR
    @GetMapping("/mesa/crear")
    public String crearMesa(@RequestParam(required = false) Integer id, Model model) {
        Mesa mesa = (id != null) ? mesaService.buscarPorIdMesa(id) : null;
        if (mesa == null) mesa = new Mesa();
        model.addAttribute("mesa", mesa);
        return "mesa/formMesa"; // crea esta vista
    }

    // GUARDAR
    @PostMapping("/mesa/guardar")
    public String guardarMesa(@ModelAttribute Mesa mesa) {
        Mesa guardada = mesaService.guardarMesa(mesa);
        return "redirect:/mesas";
    }

    // ELIMINAR
    @PostMapping("/mesa/eliminar/{id}")
    public String eliminarMesa(@PathVariable("id") Integer id) {
        if (id != null) {
            mesaService.eliminarMesa(id);
        }
        return "redirect:/mesas";
    }
}
