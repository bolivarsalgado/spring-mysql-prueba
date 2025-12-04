package tec.bolivar.controller;

import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import tec.bolivar.model.Perfil;
import tec.bolivar.model.Usuario;
import tec.bolivar.service.IPerfilService;
import tec.bolivar.service.IUsuarioService;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private IUsuarioService serviceUsuario;

    @Autowired
    private IPerfilService servicePerfil;

    // LISTA
    @GetMapping({"/lista", ""})
    public String listar(Model model) {
        model.addAttribute("usuarios", serviceUsuario.buscarTodos());
        return "usuarios/listaUsuarios";
    }

    // NUEVO
    @GetMapping("/crear")
    public String crear(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("perfiles", servicePerfil.buscarTodos());
        return "usuarios/formUsuario";
    }

    // EDITAR
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable("id") Integer id, Model model) {
        Usuario usuario = serviceUsuario.buscarPorId(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("perfiles", servicePerfil.buscarTodos());
        return "usuarios/formUsuario";
    }

    // GUARDAR (crear / editar)
    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Usuario usuario,
            @RequestParam(value = "perfilesSeleccionados", required = false) List<Integer> perfilesIds) {

        if (perfilesIds != null) {
            List<Perfil> perfiles = servicePerfil.buscarPorIds(perfilesIds);
            usuario.setPerfiles(new HashSet<>(perfiles));
        } else {
            usuario.setPerfiles(new HashSet<>());
        }

        serviceUsuario.guardar(usuario);
        return "redirect:/usuarios/lista";
    }

    // ELIMINAR
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable("id") Integer id) {
        serviceUsuario.eliminar(id);
        return "redirect:/usuarios/lista";
    }
}
