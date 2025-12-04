package tec.bolivar.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import tec.bolivar.model.Perfil;
import tec.bolivar.service.IPerfilService;

@Controller
@RequestMapping("/perfiles")
public class PerfilController {

    @Autowired
    private IPerfilService servicePerfil;

    @GetMapping("/lista")
    public String listar(Model model) {
        model.addAttribute("perfiles", servicePerfil.buscarTodos());
        return "usuarios/listaPerfiles";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        model.addAttribute("perfil", new Perfil());
        return "usuarios/formPerfil";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Perfil perfil) {
        servicePerfil.guardar(perfil);
        return "redirect:/perfiles/lista";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable("id") Integer id) {
        servicePerfil.eliminar(id);
        return "redirect:/perfiles/lista";
    }
}
