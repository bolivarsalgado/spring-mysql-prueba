package tec.bolivar.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import tec.bolivar.model.Empleado;
import tec.bolivar.model.Puesto;
import tec.bolivar.service.IEmpleadoService;

import java.util.List;

@Controller
public class EmpleadoController {

    @Autowired
    private IEmpleadoService service;

    // ====== LISTAR EMPLEADOS (con filtros opcionales) ======
    @GetMapping("/empleados")
    public String listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Puesto puesto,
            Model model
    ) {
        List<Empleado> lista;

        if ((q != null && !q.isBlank()) || puesto != null) {
            String nombre = (q != null && !q.isBlank()) ? q.trim() : null;
            lista = service.buscarPorNombreYPuesto(nombre, puesto);
        } else {
            lista = service.listar();
        }

        model.addAttribute("empleados", lista);
        model.addAttribute("q", q);
        model.addAttribute("puesto", puesto);
        model.addAttribute("puestos", Puesto.values()); // para el <select> en la vista

        return "empleado/lista";
    }

    // ====== CREAR NUEVO EMPLEADO ======
    @GetMapping("/empleado/crear")
    public String crear(Model model) {
        model.addAttribute("empleado", new Empleado());
        model.addAttribute("puestos", Puesto.values()); // para el <select> del formulario
        return "empleado/form";
    }

    // ====== GUARDAR (NUEVO O EDITADO) ======
    @PostMapping("/empleado/guardar")
    public String guardar(@ModelAttribute Empleado empleado) {

        // Guardar empleado y usuario asociado
        service.guardarEmpleado(empleado);

        // Datos para mensaje
        String username = empleado.getClave();
        String password = "12345"; // contraseña inicial fija

        return "redirect:/empleados?ok=Empleado+guardado&user=" + username + "&pass=" + password;
    }


    // ====== EDITAR EMPLEADO EXISTENTE ======
    @GetMapping("/empleado/editar/{clave}")
    public String editar(@PathVariable String clave, Model model) {
        Empleado empleado = service.buscarPorClave(clave);
        if (empleado == null) {
            return "redirect:/empleados?err=no_encontrado";
        }
        model.addAttribute("empleado", empleado);
        model.addAttribute("puestos", Puesto.values()); // para el <select> del formulario
        return "empleado/form";
    }

    // ====== ELIMINAR EMPLEADO ======
    @GetMapping("/empleado/eliminar/{clave}")
    public String eliminar(@PathVariable String clave) {
        service.eliminarEmpleado(clave);
        return "redirect:/empleados?ok=eliminado";
    }
}
