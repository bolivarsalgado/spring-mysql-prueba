package tec.bolivar.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import tec.bolivar.model.DetallePedido;
import tec.bolivar.model.Pedido;
import tec.bolivar.model.Producto;
import tec.bolivar.service.IDetallePedidoService;
import tec.bolivar.service.IPedidoService;
import tec.bolivar.service.IProductoService;

@Controller
public class DetallePedidoController {

    @Autowired private IDetallePedidoService serviceDetalle;
    @Autowired private IPedidoService servicePedido;
    @Autowired private IProductoService serviceProducto;

    /** Mostrar el pedido y sus detalles en /pedido/{id} */
    @GetMapping("/pedido/{id}")
    public String mostrarPedidoConDetalles(@PathVariable("id") Integer idPedido, Model model) {
        Pedido pedido = servicePedido.buscarPorIdPedido(idPedido);
        if (pedido == null) {
            return "redirect:/pedidos";
        }

        List<DetallePedido> detalles = serviceDetalle.buscarPorIdPedido(idPedido);

        List<Map<String, Object>> detalleLista = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (DetallePedido d : detalles) {
            Producto p = serviceProducto.buscarPorIdProducto(d.getIdProducto());
            if (p != null) {
                Map<String, Object> fila = new HashMap<>();

                // Precio unitario: si el detalle no lo tiene, usar el del producto (double -> BigDecimal)
                BigDecimal precioUnitario = (d.getPrecioUnitario() != null)
                        ? d.getPrecioUnitario()
                        : BigDecimal.valueOf(p.getPrecio());

                int cantidad = (d.getCantidad() != null) ? d.getCantidad() : 0;
                BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
                total = total.add(subtotal);

                fila.put("producto", p);          // en Thymeleaf: ${fila.producto.nombre}
                fila.put("cantidad", cantidad);
                fila.put("precioUnitario", precioUnitario);
                fila.put("subtotal", subtotal);

                detalleLista.add(fila);
            }
        }

        model.addAttribute("pedido", pedido);
        model.addAttribute("detalleLista", detalleLista);
        model.addAttribute("total", total);

        // 👈 carpeta Pedidos (P mayúscula)
        return "Pedidos/detalle";
    }

    /** Form para agregar un producto a un pedido */
    @GetMapping("/pedido/{id}/agregar-producto")
    public String mostrarFormularioAgregar(@PathVariable("id") Integer idPedido, Model model) {
        Pedido pedido = servicePedido.buscarPorIdPedido(idPedido);
        if (pedido == null) return "redirect:/pedidos";

        model.addAttribute("pedido", pedido);
        model.addAttribute("productos", serviceProducto.buscarTodosProducto());
        model.addAttribute("nuevoDetalle", new DetallePedido());

        // 👈 también en carpeta Pedidos
        return "Pedidos/formAgregarProducto";
    }

    /** Guardar nuevo detalle y volver al detalle del pedido */
    @PostMapping("/pedido/{id}/detalle/guardar")
    public String guardarDetallePedido(@PathVariable("id") Integer idPedido,
                                       @ModelAttribute DetallePedido nuevoDetalle) {
        nuevoDetalle.setIdPedido(idPedido);

        // Si no viene precioUnitario, tomarlo del producto (double -> BigDecimal)
        Producto producto = serviceProducto.buscarPorIdProducto(nuevoDetalle.getIdProducto());
        if (producto != null && nuevoDetalle.getPrecioUnitario() == null) {
            nuevoDetalle.setPrecioUnitario(BigDecimal.valueOf(producto.getPrecio()));
        }

        // Si no viene cantidad, por defecto 1
        if (nuevoDetalle.getCantidad() == null || nuevoDetalle.getCantidad() <= 0) {
            nuevoDetalle.setCantidad(1);
        }

        serviceDetalle.guardarDetalle(nuevoDetalle);
        return "redirect:/pedido/" + idPedido;
    }
}
