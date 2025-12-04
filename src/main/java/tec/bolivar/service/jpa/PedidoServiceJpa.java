package tec.bolivar.service.jpa;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import org.springframework.context.annotation.Primary;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tec.bolivar.model.Pedido;
import tec.bolivar.repository.PedidoRepository;
import tec.bolivar.service.IDetallePedidoService;
import tec.bolivar.service.IPedidoService;
import org.springframework.security.core.Authentication;

@Service
@Primary // implementación por defecto
public class PedidoServiceJpa implements IPedidoService {

    private final PedidoRepository pedidoRepo;
    private final IDetallePedidoService detalleService;

    public PedidoServiceJpa(PedidoRepository pedidoRepo,
                            IDetallePedidoService detalleService) {
        this.pedidoRepo = pedidoRepo;
        this.detalleService = detalleService;
    }

    // ---------- CRUD ----------
    @Override
    @Transactional
    public Pedido guardarPedido(Pedido pedido) {
        if (pedido == null) return null;
        if (pedido.getFecha() == null) {
            pedido.setFecha(LocalDateTime.now());
        }
        return pedidoRepo.save(pedido);
    }

    @Override
    @Transactional
    public void eliminarPedido(Integer id) {
        if (id == null) return;
        pedidoRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarTodosPedidos() {
        return pedidoRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Pedido buscarPorIdPedido(Integer idPedido) {
        if (idPedido == null) return null;
        return pedidoRepo.findById(idPedido).orElse(null);
    }

    // ---------- Consultas ----------
    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorIdCliente(Integer idCliente) {
        if (idCliente == null) return Collections.emptyList();
        return pedidoRepo.findByCliente_Id(idCliente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorFecha(LocalDateTime fecha) {
        if (fecha == null) return Collections.emptyList();
        return pedidoRepo.findByFecha(fecha);
    }

    // Dinero con BigDecimal
    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorTotal(BigDecimal total) {
        if (total == null) return Collections.emptyList();
        return pedidoRepo.findByTotal(total);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorRangoFechas(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) return Collections.emptyList();
        return pedidoRepo.findByFechaBetween(desde, hasta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorRangoTotal(BigDecimal minimo, BigDecimal maximo) {
        if (minimo == null || maximo == null) return Collections.emptyList();
        return pedidoRepo.findByTotalBetween(minimo, maximo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorClienteYFechas(Integer idCliente, LocalDateTime desde, LocalDateTime hasta) {
        if (idCliente == null || desde == null || hasta == null) return Collections.emptyList();
        return pedidoRepo.findByCliente_IdAndFechaBetween(idCliente, desde, hasta);
    }

    // Compatibilidad si aún se usa Double en algún lugar
    /** @deprecated Usa {@link #buscarPorTotal(BigDecimal)} */
    @Deprecated
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorTotal(Double total) {
        if (total == null) return Collections.emptyList();
        return buscarPorTotal(BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP));
    }

    // ---------- Recalcular total del pedido ----------
    @Override
    @Transactional
    public void actualizarTotal(Integer idPedido) {
        if (idPedido == null) return;

        Pedido pedido = buscarPorIdPedido(idPedido);
        if (pedido == null) return;

        var detalles = detalleService.buscarPorIdPedido(idPedido);

        BigDecimal total = detalles.stream()
            .map(d -> {
                BigDecimal pu = d.getPrecioUnitario() != null ? d.getPrecioUnitario() : BigDecimal.ZERO;
                int cant = d.getCantidad() != null ? d.getCantidad() : 0;
                return pu.multiply(BigDecimal.valueOf(cant));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);

        pedido.setTotal(total);
        guardarPedido(pedido);
    }

    // ---------- Búsquedas por empleado / mesero ----------

    /**
     * OJO: tu Empleado tiene PK String (clave). Este método está en la interfaz con Integer,
     * así que lo dejo solo como compatibilidad. Si no lo usas en ningún lado,
     * incluso podríamos borrarlo del interface.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorEmpleado(Integer idEmpleado) {
        // No aplica bien porque Empleado.clave es String
        return Collections.emptyList();
    }

    /**
     * Mesero = empleado cuya clave coincide con el username.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorMesero(String username) {
        if (username == null || username.isBlank()) return Collections.emptyList();
        return pedidoRepo.findByEmpleado_Clave(username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPorMeseroYFechas(String username,
                                               LocalDateTime desde,
                                               LocalDateTime hasta) {
        if (username == null || username.isBlank() || desde == null || hasta == null) {
            return Collections.emptyList();
        }
        return pedidoRepo.findByEmpleado_ClaveAndFechaBetween(username, desde, hasta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosDelMeseroActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Collections.emptyList();

        String username = auth.getName(); // asumes que coincide con Empleado.clave
        if (username == null || username.isBlank()) return Collections.emptyList();

        // Reutilizamos la lógica anterior
        return buscarPorMesero(username);
    }
}
