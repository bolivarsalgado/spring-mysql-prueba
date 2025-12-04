package tec.bolivar.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tec.bolivar.model.Producto;
import tec.bolivar.service.IProductoService;

@Controller
@RequestMapping("/productos")
public class ProductosController {

    @Autowired
    private IProductoService serviceProducto;

    // 📂 Raíz de uploads dentro del contenedor (mapeado a C:\productos en Windows)
    @Value("${app.upload.dir:/productos}")
    private String uploadRoot;

    /* ================= LISTA ================= */
    @GetMapping
    public String mostrarListaProducto(Model model) {
        model.addAttribute("productoLista", serviceProducto.buscarTodosProducto());
        model.addAttribute("filtroTipo", null);
        model.addAttribute("filtroNombre", null);
        model.addAttribute("filtroMin", null);
        model.addAttribute("filtroMax", null);
        return "producto/listaProducto";
    }

    /* ================= BUSCAR POR TIPO ================= */
    @GetMapping("/buscar/tipo")
    public String buscarPorTipo(@RequestParam(name = "tipo", required = false) String tipoStr,
                                Model model,
                                RedirectAttributes flash) {

        if (!StringUtils.hasText(tipoStr)) {
            flash.addFlashAttribute("error", "Debes indicar un tipo numérico.");
            return "redirect:/productos";
        }

        try {
            Integer tipo = Integer.valueOf(tipoStr);
            List<Producto> lista = serviceProducto.buscarPorTipo(tipo);

            model.addAttribute("productoLista", lista);
            model.addAttribute("filtroTipo", tipo);
            model.addAttribute("filtroNombre", null);
            model.addAttribute("filtroMin", null);
            model.addAttribute("filtroMax", null);
            model.addAttribute("ok", "Filtrando por tipo: " + tipo);

            return "producto/listaProducto";
        } catch (NumberFormatException ex) {
            flash.addFlashAttribute("error", "El tipo debe ser un número entero.");
            return "redirect:/productos";
        }
    }

    /* ================= BUSCAR POR NOMBRE ================= */
    @GetMapping("/buscar/nombre")
    public String buscarPorNombre(@RequestParam("q") String q, Model model) {
        List<Producto> lista = serviceProducto.buscarPorNombre(q);
        model.addAttribute("productoLista", lista);
        model.addAttribute("filtroTipo", null);
        model.addAttribute("filtroNombre", q);
        model.addAttribute("filtroMin", null);
        model.addAttribute("filtroMax", null);
        model.addAttribute("ok", "Resultados para: " + q);
        return "producto/listaProducto";
    }

    /* ================= PRECIO MAYOR O IGUAL ================= */
    @GetMapping("/buscar/precio-mayor")
    public String buscarPrecioMayor(@RequestParam("min") String min,
                                    Model model,
                                    RedirectAttributes flash) {
        try {
            Double minimo = Double.valueOf(min);
            List<Producto> lista = serviceProducto.buscarPrecioMayorIgual(minimo);
            model.addAttribute("productoLista", lista);
            model.addAttribute("filtroTipo", null);
            model.addAttribute("filtroNombre", null);
            model.addAttribute("filtroMin", minimo);
            model.addAttribute("filtroMax", null);
            model.addAttribute("ok", "Precio ≥ " + minimo);
            return "producto/listaProducto";
        } catch (NumberFormatException ex) {
            flash.addFlashAttribute("error", "El valor mínimo no es válido.");
            return "redirect:/productos";
        }
    }

    /* ================= PRECIO MENOR O IGUAL ================= */
    @GetMapping("/buscar/precio-menor")
    public String buscarPrecioMenor(@RequestParam("max") String max,
                                    Model model,
                                    RedirectAttributes flash) {
        try {
            Double maximo = Double.valueOf(max);
            List<Producto> lista = serviceProducto.buscarPrecioMenorIgual(maximo);
            model.addAttribute("productoLista", lista);
            model.addAttribute("filtroTipo", null);
            model.addAttribute("filtroNombre", null);
            model.addAttribute("filtroMin", null);
            model.addAttribute("filtroMax", maximo);
            model.addAttribute("ok", "Precio ≤ " + maximo);
            return "producto/listaProducto";
        } catch (NumberFormatException ex) {
            flash.addFlashAttribute("error", "El valor máximo no es válido.");
            return "redirect:/productos";
        }
    }

    /* ================= DETALLE ================= */
    @GetMapping("/{id}")
    public String verDetalleProducto(@PathVariable Integer id, Model model) {
        var producto = serviceProducto.buscarPorIdProducto(id);
        if (producto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
        model.addAttribute("producto", producto);
        return "producto/detalle";
    }

    /* ================= FORM NUEVO ================= */
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("producto", new Producto());
        return "producto/formProducto";
    }

    /* ================= GUARDAR (CREAR / EDITAR) ================= */
    @PostMapping("/guardar")
    public String guardarProducto(
            @ModelAttribute("producto") Producto producto,
            @RequestParam(value = "archivoImagen", required = false) MultipartFile archivoImagen,
            RedirectAttributes flash) {

        try {
            // Si es edición y no se sube imagen → conservar la anterior
            if (producto.getId() != null) {
                Producto existente = serviceProducto.buscarPorIdProducto(producto.getId());
                if (existente != null && (archivoOrigenVacio(archivoImagen))) {
                    producto.setFotoProducto(existente.getFotoProducto());
                }
            }

            // Si viene una nueva imagen → validar y copiar a /productos/images
            if (archivoImagen != null && !archivoImagen.isEmpty()) {
                validarImagen(archivoImagen);
                String nombre = nombreSeguro(archivoImagen);

                // 📂 /productos/images dentro del contenedor (→ C:\productos\images en Windows)
                Path dir = Paths.get(uploadRoot, "images").toAbsolutePath().normalize();
                Files.createDirectories(dir);

                Path destino = dir.resolve(nombre);
                try (InputStream in = archivoImagen.getInputStream()) {
                    Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
                }

                // Guardamos solo el nombre; la vista usa /images/{file}
                producto.setFotoProducto(nombre);
            } else if (!StringUtils.hasText(producto.getFotoProducto())) {
                // Si no tiene imagen asignada (nuevo) → foto por defecto
                producto.setFotoProducto("foto.png");
            }

        } catch (IOException e) {
            flash.addFlashAttribute("error", "No se pudo guardar la imagen: " + e.getMessage());
            return "redirect:/productos/nuevo";
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/productos/nuevo";
        }

        serviceProducto.guardarProducto(producto);
        flash.addFlashAttribute("ok", "Producto guardado correctamente.");
        return "redirect:/productos";
    }

    private boolean archivoOrigenVacio(MultipartFile archivo) {
        return (archivo == null || archivo.isEmpty());
    }

    /* ================== Helpers de imagen ================== */

    private static void validarImagen(MultipartFile f) {
        if (f.getContentType() == null || !f.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen válida.");
        }
    }

    private static String nombreSeguro(MultipartFile f) {
        String original = Objects.requireNonNull(f.getOriginalFilename())
                .replaceAll("[\\\\/:*?\"<>|]", "_");
        return "prod_" + UUID.randomUUID() + "_" + original;
    }
}
