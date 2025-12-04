package tec.bolivar.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tec.bolivar.model.Cliente;
import tec.bolivar.service.IClienteService;

@Controller
public class ClienteController {

    private final IClienteService serviceCliente;
    private final JdbcTemplate jdbcTemplate;
    private final AtomicInteger sequence = new AtomicInteger(0);

    // 📂 Directorio de subida, viene de application.properties
    // app.upload.dir=/productos   (dentro del contenedor)
    @Value("${app.upload.dir:/productos}")
    private String uploadDir;

    public ClienteController(IClienteService serviceCliente,
                             JdbcTemplate jdbcTemplate) {
        this.serviceCliente = serviceCliente;
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initSequence() {
        sequence.set(
            serviceCliente.buscarTodosCliente().stream()
                .map(Cliente::getId).filter(id -> id != null && id > 0)
                .mapToInt(Integer::intValue).max().orElse(0)
        );
    }

    @GetMapping("/lista")
    public String lista(Model model) {
        model.addAttribute("clienteLista", serviceCliente.buscarTodosCliente());
        return "listaClientes";
    }

    @GetMapping({"/ver/{id}", "/ver"})
    public String ver(@PathVariable(required = false) Integer id, Model model) {
        if (id == null || id <= 0) return "redirect:/lista?err=sinId";
        Cliente c = serviceCliente.buscarPorIdCliente(id);
        if (c == null) return "redirect:/lista?notFound=true";
        model.addAttribute("cliente", c);
        return "cliente/detalle";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "cliente/CrearCliente";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id, Model model) {
        if (id == null || id <= 0) return "redirect:/lista?err=sinId";
        Cliente c = serviceCliente.buscarPorIdCliente(id);
        if (c == null) return "redirect:/lista?notFound=true";
        model.addAttribute("cliente", c);
        model.addAttribute("modo", "edit");
        return "cliente/CrearCliente";
    }

    @PostMapping("/guardar")
    public String guardar(Cliente cliente,
                          @RequestParam(value = "archivo", required = false) MultipartFile archivo,
                          @RequestParam(value = "redirectTo", required = false) String redirectTo) throws IOException {

        // 🔹 Si es edición y NO se sube archivo → conservar la foto actual y username
        if (cliente.getId() != null) {
            Cliente existente = serviceCliente.buscarPorIdCliente(cliente.getId());
            if (existente != null) {

                if (archivo == null || archivo.isEmpty()) {
                    cliente.setFotocliente(existente.getFotocliente());
                }

                if (cliente.getUsername() == null || cliente.getUsername().isBlank()) {
                    cliente.setUsername(existente.getUsername());
                }
            }
        }

        // 🔹 Si se sube archivo → validar y guardar en /productos
        if (archivo != null && !archivo.isEmpty()) {
            validarImagen(archivo);
            String nombre = nombreSeguro(archivo);

            // 📂 Ruta real dentro del contenedor (montada a C:\productos en Windows)
            Path root = Paths.get(uploadDir).toAbsolutePath();
            copiarImagen(archivo, root.resolve(nombre));

            cliente.setFotocliente(nombre);
        }

        // 🔹 Si NO tiene username → usar el email como username
        if (cliente.getUsername() == null || cliente.getUsername().isBlank()) {
            cliente.setUsername(cliente.getEmail());
        }

        // 🔹 Guardar cliente (JPA)
        serviceCliente.guardarCliente(cliente);

        // 🔐 Crear usuario para login si no existe
        crearUsuarioDeClienteSiNoExiste(cliente);

        if ("lista".equalsIgnoreCase(redirectTo)) {
            return "redirect:/lista?ok=Cliente+actualizado";
        }
        return "redirect:/ver/" + cliente.getId();
    }

    private void crearUsuarioDeClienteSiNoExiste(Cliente cliente) {
        if (cliente.getUsername() == null || cliente.getUsername().isBlank()) {
            return;
        }

        String username = cliente.getUsername();

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE username = ?",
                Integer.class,
                username
        );

        if (count != null && count > 0) {
            return;
        }

        String rawPassword = (cliente.getTelefono() != null && !cliente.getTelefono().isBlank())
                ? cliente.getTelefono()
                : "1234";

        String password = rawPassword; // NoOpPasswordEncoder

        jdbcTemplate.update(
                "INSERT INTO usuario (username, password, estatus, nombre, email, fechaRegistro) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                username,
                password,
                1,
                cliente.getNombre() + " " + cliente.getApellidos(),
                cliente.getEmail(),
                Date.valueOf(LocalDate.now())
        );

        Integer idUsuario = jdbcTemplate.queryForObject(
                "SELECT id FROM usuario WHERE username = ?",
                Integer.class,
                username
        );

        if (idUsuario == null) {
            return;
        }

        Integer idPerfilCliente = null;
        try {
            idPerfilCliente = jdbcTemplate.queryForObject(
                    "SELECT id FROM perfil WHERE nombre = 'CLIENTE'",
                    Integer.class
            );
        } catch (Exception e) {
            System.out.println("Perfil CLIENTE no encontrado en tabla perfil.");
        }

        if (idPerfilCliente != null) {
            jdbcTemplate.update(
                    "INSERT INTO usuarioperfil (usuario_id, perfil_id) VALUES (?, ?)",
                    idUsuario,
                    idPerfilCliente
            );
        }
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarPantalla(@PathVariable Integer id, Model model) {
        if (id == null || id <= 0) return "redirect:/lista?err=sinId";
        Cliente c = serviceCliente.buscarPorIdCliente(id);
        if (c == null) return "redirect:/lista?notFound=true";

        model.addAttribute("cliente", c);
        model.addAttribute("modo", "delete");
        return "cliente/CrearCliente";
    }

    @PostMapping("/eliminar")
    public String eliminarDefinitivo(@RequestParam("id") Integer id) {
        if (id != null && id > 0) {
            serviceCliente.eliminarPorId(id);
            return "redirect:/lista?ok=Cliente+eliminado";
        }
        return "redirect:/lista?err=Id+invalido";
    }

    // ================== Helpers de imagen ==================

    private static void validarImagen(MultipartFile f) {
        if (f.getContentType() == null || !f.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }
    }

    private static String nombreSeguro(MultipartFile f) {
        String original = Objects.requireNonNull(f.getOriginalFilename())
                .replaceAll("[\\\\/:*?\"<>|]", "_");
        return UUID.randomUUID() + "_" + original;
    }

    private static void copiarImagen(MultipartFile f, Path destino) throws IOException {
        Files.createDirectories(destino.getParent());
        try (InputStream in = f.getInputStream()) {
            Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
