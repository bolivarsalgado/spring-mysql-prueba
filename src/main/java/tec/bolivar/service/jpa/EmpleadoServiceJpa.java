package tec.bolivar.service.jpa;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tec.bolivar.model.Empleado;
import tec.bolivar.model.Perfil;
import tec.bolivar.model.Puesto;
import tec.bolivar.model.Usuario;
import tec.bolivar.repository.EmpleadoRepository;
import tec.bolivar.repository.PerfilRepository;
import tec.bolivar.repository.UsuarioRepository;
import tec.bolivar.service.IEmpleadoService;

@Service
@Primary
public class EmpleadoServiceJpa implements IEmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public EmpleadoServiceJpa(EmpleadoRepository empleadoRepository,
                              UsuarioRepository usuarioRepository,
                              PerfilRepository perfilRepository,
                              PasswordEncoder passwordEncoder) {
        this.empleadoRepository = empleadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =====================================================
    // ================ IMPLEMENTACIÓN MÉTODOS =============
    // =====================================================

    @Override
    public List<Empleado> listar() {
        return empleadoRepository.findAll();
    }

    @Override
    public Empleado buscarPorClave(String clave) {
        return empleadoRepository.findById(clave).orElse(null);
    }

    /**
     * Guarda el empleado y crea/actualiza el usuario asociado.
     */
    @Override
    @Transactional
    public Empleado guardarEmpleado(Empleado empleado) {

        // 1) Guardar / actualizar empleado
        Empleado guardado = empleadoRepository.save(empleado);

        // 2) Buscar si ya existe un usuario con ese username (SIN agregar métodos nuevos al repo)
        Usuario usuario = usuarioRepository.findAll().stream()
                .filter(u -> Objects.equals(u.getUsername(), guardado.getClave()))
                .findFirst()
                .orElse(null);

        if (usuario == null) {
            usuario = new Usuario();
            usuario.setUsername(guardado.getClave());              // ej: mesero3
            usuario.setFechaRegistro(new Date());
            usuario.setEstatus(1);
            usuario.setPassword(passwordEncoder.encode("12345"));  // contraseña por defecto
            usuario.setPrimerAcceso(1);                            // 👈 primer login obligatorio
        }


        // Actualizar datos básicos
        usuario.setNombre(guardado.getNombreCompleto());
        // Si en el futuro pones email en Empleado, aquí harías: usuario.setEmail(guardado.getEmail());

        // 3) Asignar perfil según el puesto (IDs fijos que ya tienes en PERFIL)
        Integer perfilId = switch (guardado.getPuesto()) {
            case MESERO -> 10;
            case CAJERO -> 3;
            case COCINERO -> 12;
            default -> null;
        };

        if (perfilId != null) {
            Perfil perfil = perfilRepository.findById(perfilId)
                    .orElseThrow(() -> new IllegalStateException(
                            "No existe el perfil con ID: " + perfilId + " en la tabla PERFIL"));

            // Evitar duplicados
            if (!usuario.getPerfiles().contains(perfil)) {
                usuario.getPerfiles().add(perfil);
            }
        }

        usuarioRepository.save(usuario);

        return guardado;
    }

    @Override
    public void eliminarEmpleado(String clave) {
        empleadoRepository.deleteById(clave);
        // Si quisieras, aquí podrías también eliminar el usuario cuyo username sea esa clave.
    }

    @Override
    public List<Empleado> buscarPorPuesto(Puesto puesto) {
        return empleadoRepository.findByPuesto(puesto);
    }

    @Override
    public List<Empleado> buscarPorNombreYPuesto(String nombre, Puesto puesto) {
        return empleadoRepository.buscarPorNombreYPuesto(nombre, puesto);
    }
}
