package tec.bolivar.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tec.bolivar.model.Usuario;
import tec.bolivar.repository.UsuarioRepository;

import java.util.Objects;

@Controller
@RequestMapping("/cuenta")
public class CuentaController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CuentaController(UsuarioRepository usuarioRepository,
                            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // DTO para el formulario
    public static class PrimerAccesoForm {
        private String email;
        private String nuevaPassword;
        private String repetirPassword;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getNuevaPassword() { return nuevaPassword; }
        public void setNuevaPassword(String nuevaPassword) { this.nuevaPassword = nuevaPassword; }

        public String getRepetirPassword() { return repetirPassword; }
        public void setRepetirPassword(String repetirPassword) { this.repetirPassword = repetirPassword; }
    }

    // Mostrar formulario de primer acceso
    @GetMapping("/primer-acceso")
    public String mostrarFormularioPrimerAcceso(Model model, Authentication authentication) {

        // Si no hay sesión válida, lo mandamos al login
        if (authentication == null) {
            return "redirect:/login";
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new PrimerAccesoForm());
        }

        return "cuenta/primer-acceso";
    }

    // Procesar formulario
    @PostMapping("/primer-acceso")
    public String procesarPrimerAcceso(@ModelAttribute("form") PrimerAccesoForm form,
                                       Authentication authentication,
                                       RedirectAttributes redirectAttrs) {

        if (authentication == null) {
            redirectAttrs.addFlashAttribute("error", "Sesión no válida. Vuelve a iniciar sesión.");
            return "redirect:/login";
        }

        String username = authentication.getName();

        Usuario usuario = usuarioRepository.findAll().stream()
                .filter(u -> Objects.equals(u.getUsername(), username))
                .findFirst()
                .orElse(null);

        if (usuario == null) {
            redirectAttrs.addFlashAttribute("error", "No se encontró el usuario autenticado.");
            return "redirect:/login?error";
        }

        // Validar correo
        if (form.getEmail() == null || form.getEmail().isBlank()) {
            redirectAttrs.addFlashAttribute("error", "El correo electrónico es obligatorio.");
            redirectAttrs.addFlashAttribute("form", form);
            return "redirect:/cuenta/primer-acceso";
        }

        // Validar contraseñas
        if (form.getNuevaPassword() == null || form.getNuevaPassword().isBlank()
                || form.getRepetirPassword() == null || form.getRepetirPassword().isBlank()) {
            redirectAttrs.addFlashAttribute("error", "La contraseña y su confirmación son obligatorias.");
            redirectAttrs.addFlashAttribute("form", form);
            return "redirect:/cuenta/primer-acceso";
        }

        if (!form.getNuevaPassword().equals(form.getRepetirPassword())) {
            redirectAttrs.addFlashAttribute("error", "Las contraseñas no coinciden.");
            redirectAttrs.addFlashAttribute("form", form);
            return "redirect:/cuenta/primer-acceso";
        }

        // Actualizar datos
        usuario.setEmail(form.getEmail().trim());
        usuario.setPassword(passwordEncoder.encode(form.getNuevaPassword()));
        usuario.setPrimerAcceso(0); // ya no es primer acceso

        usuarioRepository.save(usuario);

        redirectAttrs.addFlashAttribute("msg", "Tus datos se actualizaron correctamente.");
        return "redirect:/";
    }
}
