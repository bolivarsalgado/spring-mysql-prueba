package tec.bolivar.Security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tec.bolivar.model.Usuario;
import tec.bolivar.repository.UsuarioRepository;

import java.io.IOException;
import java.util.Objects;

@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UsuarioRepository usuarioRepository;

    public CustomLoginSuccessHandler(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String username = authentication.getName();

        Usuario usuario = usuarioRepository.findAll().stream()
                .filter(u -> Objects.equals(u.getUsername(), username))
                .findFirst()
                .orElse(null);

        if (usuario != null &&
                ( (usuario.getPrimerAcceso() != null && usuario.getPrimerAcceso() == 1)
                  || usuario.getEmail() == null )) {

            // Primer acceso → completar datos
            response.sendRedirect(request.getContextPath() + "/cuenta/primer-acceso");
        } else {
            // Acceso normal → home
            response.sendRedirect(request.getContextPath() + "/");
        }
    }
}
