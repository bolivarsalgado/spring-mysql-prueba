package tec.bolivar.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

// 🔐 SECURITY
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import tec.bolivar.model.Cliente;
import tec.bolivar.model.DetallePedido;
import tec.bolivar.model.Empleado;
import tec.bolivar.model.Pedido;
import tec.bolivar.model.Producto;
import tec.bolivar.pdf.TicketPdfService;
import tec.bolivar.repository.ProductoRepository;
import tec.bolivar.service.IClienteService;
import tec.bolivar.service.IDetallePedidoService;
import tec.bolivar.service.IEmpleadoService;
import tec.bolivar.service.IPedidoService;
import tec.bolivar.service.IReservaService;

@Controller
public class PedidoController {

    @Autowired private IClienteService clienteService;
    @Autowired private IPedidoService servicePedido;
    @Autowired private IDetallePedidoService serviceDetalle;
    @Autowired private ProductoRepository productoRepo;
    @Autowired private IEmpleadoService empleadoService;
    @Autowired private IReservaService reservaService;

    // ✅ Servicio para PDF de ticket
    @Autowired private TicketPdfService ticketPdfService;

    // ===== selects globales =====
    @ModelAttribute("clientes")
    public List<Cliente> cargarClientes() {
        return clienteService.buscarTodosCliente();
    }

    @ModelAttribute("empleados")
    public List<Empleado> cargarEmpleados() {
        return empleadoService.listar();
    }

    // ===== listado =====
    @GetMapping("/pedidos")
    public String mostrarListaPedidos(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean esMesero = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MESERO"));

        List<Pedido> lista;

        if (esMesero) {
            // 🔹 MESERO: solo ve SUS pedidos
            lista = servicePedido.buscarPorMesero(username);
        } else {
            // 🔹 Otros roles: ven todo
            lista = servicePedido.buscarTodosPedidos();
        }

        model.addAttribute("pedidoLista", lista);
        // 👈 carpeta Pedidos
        return "Pedidos/listaPedido";
    }

    // ===== form crear/editar =====
    @GetMapping("/pedido/crear")
    public String crearPedido(@RequestParam(required = false) Integer id, Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean esMesero = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MESERO"));

        Pedido pedido = (id != null) ? servicePedido.buscarPorIdPedido(id) : new Pedido();
        if (pedido == null) pedido = new Pedido();
        if (pedido.getFecha() == null) pedido.setFecha(LocalDateTime.now());
        if (pedido.getCliente() == null) pedido.setCliente(new Cliente());
        if (pedido.getEmpleado() == null) pedido.setEmpleado(new Empleado());

        // ✅ Si es MESERO, pre-asignamos su propio empleado (clave = username)
        if (esMesero) {
            Empleado emp = empleadoService.buscarPorClave(username); // método en tu servicio
            if (emp != null) {
                pedido.setEmpleado(emp);
            }
        }

        LocalDate hoy = LocalDate.now(ZoneId.of("America/Mexico_City"));
        var reservasHoy = reservaService.buscarPorFechaYEstatus(hoy, "CONFIRMADA");

        model.addAttribute("pedido", pedido);
        model.addAttribute("productos", productoRepo.findAll());
        model.addAttribute("reservasHoy", reservasHoy);

        // 👈 carpeta Pedidos
        return "Pedidos/formPedido";
    }


    // ===== eliminar =====
    @PostMapping("/pedido/eliminar/{id}")
    @Transactional
    public String eliminarPedido(@PathVariable Integer id) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean esMesero = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MESERO"));

        var pedido = servicePedido.buscarPorIdPedido(id);
        if (pedido == null) return "redirect:/pedidos";

        // 🔒 Si es mesero, solo puede borrar sus propios pedidos
        if (esMesero) {
            if (pedido.getEmpleado() == null ||
                !username.equals(pedido.getEmpleado().getClave())) {
                // No le corresponde este pedido
                return "redirect:/pedidos";
            }
        }

        serviceDetalle.eliminarPorIdPedido(id); // si no hay ON DELETE CASCADE
        servicePedido.eliminarPedido(id);
        return "redirect:/pedidos";
    }

    // ===== guardar =====
    @PostMapping("/pedido/guardar")
    @Transactional
    public String guardarPedido(@ModelAttribute Pedido pedido,
                                @RequestParam(value = "productosSeleccionados", required = false) List<Integer> productosIds,
                                @RequestParam(value = "idReserva", required = false) Integer idReserva) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean esMesero = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MESERO"));

        // 🔹 CLIENTE (puede ir null)
        if (pedido.getCliente() != null && pedido.getCliente().getId() != null) {
            var cli = clienteService.buscarPorIdCliente(pedido.getCliente().getId());
            if (cli != null) {
                pedido.setCliente(cli);
            } else {
                pedido.setCliente(null);
            }
        } else {
            pedido.setCliente(null);
        }

        // 🔹 EMPLEADO
        if (esMesero) {
            // ✅ El mesero SIEMPRE es el empleado asociado al usuario logueado
            Empleado emp = empleadoService.buscarPorClave(username); // clave = username
            if (emp == null) {
                // ⚠️ Esto es importante para que veas el problema claro si no coincide
                throw new IllegalStateException(
                        "No se encontró Empleado con clave = '" + username +
                        "' para el usuario mesero. Verifica que username y clave coincidan.");
            }
            pedido.setEmpleado(emp);
        } else {
            // ✅ ADMIN/Cajero: toma el empleado del formulario
            if (pedido.getEmpleado() != null && pedido.getEmpleado().getClave() != null) {
                Empleado emp = empleadoService.buscarPorClave(pedido.getEmpleado().getClave());
                if (emp != null) {
                    pedido.setEmpleado(emp);
                } else {
                    throw new IllegalStateException(
                            "Empleado con clave '" + pedido.getEmpleado().getClave() +
                            "' no existe. No se puede guardar el pedido.");
                }
            } else {
                throw new IllegalStateException(
                        "Debe seleccionar un empleado para el pedido.");
            }
        }

        // 🔹 FECHA
        if (pedido.getFecha() == null) {
            pedido.setFecha(LocalDateTime.now());
        }

        // 🔹 Enlazar reserva válida (confirmada y de hoy)
        if (idReserva != null) {
            var r = reservaService.buscarPorId(idReserva);
            var hoy = LocalDate.now(ZoneId.of("America/Mexico_City"));
            if (r != null && "CONFIRMADA".equalsIgnoreCase(r.getEstatus()) && hoy.equals(r.getFecha())) {
                pedido.setReserva(r);
            } else {
                pedido.setReserva(null);
            }
        }

        // Inicializamos total
        pedido.setTotal(BigDecimal.ZERO);
        Pedido guardado = servicePedido.guardarPedido(pedido);

        // 🔹 Construir detalles y calcular total
        BigDecimal total = BigDecimal.ZERO;
        if (productosIds != null && !productosIds.isEmpty()) {
            var productos = productoRepo.findAllById(productosIds);
            for (Producto p : productos) {
                int cant = 1; // por ahora 1 fijo
                BigDecimal precio = BigDecimal.valueOf(p.getPrecio()); // precio c/u desde el producto

                DetallePedido det = new DetallePedido();
                det.setIdPedido(guardado.getIdPedido());
                det.setIdProducto(p.getId());
                det.setCantidad(cant);
                det.setPrecioUnitario(precio);

                serviceDetalle.guardarDetalle(det);

                total = total.add(precio.multiply(BigDecimal.valueOf(cant)));
            }
        }

        guardado.setTotal(total);
        servicePedido.guardarPedido(guardado);

        return "redirect:/pedido/" + guardado.getIdPedido();
    }


    // ===== buscar con filtros =====
    @GetMapping("/pedidos/buscar")
    public String buscarPedidos(@RequestParam(required = false) Integer clienteId,
                                @RequestParam(required = false) String desde,
                                @RequestParam(required = false) String hasta,
                                Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        boolean esMesero = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MESERO"));

        LocalDateTime fDesde = null, fHasta = null;

        try {
            if (desde != null && !desde.isBlank()) {
                LocalDate d = LocalDate.parse(desde.trim()); // yyyy-MM-dd
                fDesde = d.atStartOfDay();
            }
            if (hasta != null && !hasta.isBlank()) {
                LocalDate h = LocalDate.parse(hasta.trim());
                fHasta = h.atTime(23, 59, 59);
            }
        } catch (DateTimeParseException e) {
            fDesde = null;
            fHasta = null;
        }

        List<Pedido> lista;

        if (esMesero) {
            // 🔹 MESERO: buscar SOLO dentro de sus pedidos
            if (fDesde != null && fHasta != null) {
                lista = servicePedido.buscarPorMeseroYFechas(username, fDesde, fHasta);
            } else {
                lista = servicePedido.buscarPorMesero(username);
            }
        } else {
            // 🔹 Otros roles: comportamiento normal
            if (clienteId != null && fDesde != null && fHasta != null) {
                lista = servicePedido.buscarPorClienteYFechas(clienteId, fDesde, fHasta);
            } else if (fDesde != null && fHasta != null) {
                lista = servicePedido.buscarPorRangoFechas(fDesde, fHasta);
            } else if (clienteId != null) {
                lista = servicePedido.buscarPorIdCliente(clienteId);
            } else {
                lista = servicePedido.buscarPorRangoFechas(LocalDateTime.now().minusDays(30), LocalDateTime.now());
            }
        }

        model.addAttribute("pedidoLista", lista);
        model.addAttribute("filtros", new Object() {
            public final Integer c = clienteId;
            public final String d = desde;
            public final String h = hasta;
        });

        // 👈 carpeta Pedidos
        return "Pedidos/listaPedido";
    }

    // ===== ticket PDF =====
    @GetMapping("/pedidos/{id}/ticket")
    public ResponseEntity<byte[]> generarTicket(@PathVariable Integer id) {
        var pedido = servicePedido.buscarPorIdPedido(id);
        if (pedido == null) throw new RuntimeException("Pedido no encontrado: " + id);

        var detalles = serviceDetalle.buscarPorIdPedido(id);

        // Construimos nombres de producto por id (una sola consulta)
        var ids = detalles.stream()
                .map(tec.bolivar.model.DetallePedido::getIdProducto)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();

        var productos = productoRepo.findAllById(ids);
        var nombres = productos.stream()
                .collect(java.util.stream.Collectors.toMap(
                        tec.bolivar.model.Producto::getId,
                        tec.bolivar.model.Producto::getNombre
                ));

        byte[] pdf = ticketPdfService.generarTicket(pedido, detalles, nombres);

        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=ticket_" + id + ".pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }

}
