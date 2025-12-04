package tec.bolivar.controller;

import java.util.Date;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tec.bolivar.model.Cliente;
import tec.bolivar.model.Usuario;
import tec.bolivar.model.Perfil;
import tec.bolivar.service.IClienteService;
import tec.bolivar.service.IUsuarioService;
import tec.bolivar.service.IPerfilService;

@Controller
public class RegistroClienteController {

    private final IClienteService clienteService;
    private final IUsuarioService usuarioService;
    private final IPerfilService perfilService;

    public RegistroClienteController(IClienteService clienteService,
                                     IUsuarioService usuarioService,
                                     IPerfilService perfilService) {
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
        this.perfilService = perfilService;
    }

    // ======= GET: mostrar formulario =======
    @GetMapping("/registro-cliente")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("form", new ClienteRegistroForm());
        return "cliente/registro-cliente"; // templates/clientes/registro-cliente.html
    }

    // ======= POST: procesar registro =======
    @PostMapping("/registro-cliente")
    public String registrarCliente(
            @ModelAttribute("form") ClienteRegistroForm form,
            RedirectAttributes redirectAttrs) {

        // 1) (Opcional) Validar que el username no exista
        boolean existe = usuarioService.buscarTodos().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(form.getUsername()));
        if (existe) {
            redirectAttrs.addFlashAttribute("msgRegistro",
                    "El usuario ya existe, intenta con otro nombre de usuario.");
            return "redirect:/login";
        }

        // 2) Crear registro en tabla USUARIO
        Usuario u = new Usuario();
        u.setUsername(form.getUsername());
        u.setPassword(form.getPassword()); // Usas NoOpPasswordEncoder, se guarda tal cual
        u.setNombre(form.getNombre() + " " + form.getApellidos());
        u.setEmail(form.getEmail());
        u.setEstatus(1);                 // habilitado
        u.setFechaRegistro(new Date());

        // 3) Buscar perfil CLIENTE y agregarlo al Set<Perfil>
        Perfil perfilCliente = perfilService.buscarTodos().stream()
                .filter(p -> "CLIENTE".equalsIgnoreCase(p.getNombre()))
                .findFirst()
                .orElse(null);

        if (perfilCliente != null) {
            u.getPerfiles().add(perfilCliente); // esto llenará la tabla usuarioperfil
        }

        // Guardar usuario (usuario + perfiles)
        usuarioService.guardar(u);

        // 4) Guardar registro en tabla CLIENTE
        Cliente c = new Cliente();
        c.setNombre(form.getNombre());
        c.setApellidos(form.getApellidos());
        c.setEmail(form.getEmail());
        c.setTelefono(form.getTelefono());
        c.setCredito(0);
        c.setDestacado(0);
        c.setFotocliente("logo2");
        c.setUsername(form.getUsername());   // vinculado al usuario

        clienteService.guardarCliente(c);

        // 5) Mensaje para la pantalla de login
        redirectAttrs.addFlashAttribute("msgRegistro",
                "Tu cuenta de cliente se creó correctamente. Ahora inicia sesión.");

        return "redirect:/login";
    }

    /**
     * DTO para el formulario de registro.
     */
    public static class ClienteRegistroForm {
        private String nombre;
        private String apellidos;
        private String email;
        private String telefono;
        private String username;
        private String password;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getApellidos() { return apellidos; }
        public void setApellidos(String apellidos) { this.apellidos = apellidos; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}
