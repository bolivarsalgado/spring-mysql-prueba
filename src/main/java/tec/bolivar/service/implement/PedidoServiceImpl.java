package tec.bolivar.service.implement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import tec.bolivar.model.Pedido;
import tec.bolivar.service.IPedidoService;

/**
 * Implementación EN MEMORIA de IPedidoService.
 * Solo se activa con el perfil 'mem' para no chocar con PedidoServiceJpa.
 */
@Profile("mem")
@Service
public class PedidoServiceImpl implements IPedidoService {

    private final List<Pedido> listaPedidos = new LinkedList<>();
    private final AtomicInteger secuenciaId = new AtomicInteger(0);

    // ---------- CRUD ----------
    @Override
    public List<Pedido> buscarTodosPedidos() {
        return new LinkedList<>(listaPedidos); // copia defensiva
    }

    @Override
    public Pedido buscarPorIdPedido(Integer idPedido) {
        if (idPedido == null) return null;
        return listaPedidos.stream()
                .filter(p -> Objects.equals(p.getIdPedido(), idPedido))
                .findFirst()
                .orElse(null);
    }

    /**
     * Si viene sin id -> crea y asigna id.
     * Si viene con id existente -> actualiza.
     * Asegura fecha y total no nulos.
     */
    @Override
    public synchronized Pedido guardarPedido(Pedido pedido) {
        if (pedido == null) return null;

        if (pedido.getFecha() == null) {
            pedido.setFecha(LocalDateTime.now());
        }
        if (pedido.getTotal() == null) {
            pedido.setTotal(BigDecimal.ZERO);
        }

        if (pedido.getIdPedido() == null) {
            pedido.setIdPedido(secuenciaId.incrementAndGet());
            listaPedidos.add(pedido);
        } else {
            int idx = -1;
            for (int i = 0; i < listaPedidos.size(); i++) {
                if (Objects.equals(listaPedidos.get(i).getIdPedido(), pedido.getIdPedido())) {
                    idx = i; break;
                }
            }
            if (idx >= 0) {
                listaPedidos.set(idx, pedido);
            } else {
                listaPedidos.add(pedido);
                secuenciaId.updateAndGet(curr -> Math.max(curr, pedido.getIdPedido()));
            }
        }
        return pedido;
    }

    @Override
    public synchronized void eliminarPedido(Integer idPedido) {
        if (idPedido == null) return;
        listaPedidos.removeIf(p -> Objects.equals(p.getIdPedido(), idPedido));
    }

    // ---------- Consultas básicas ----------
    @Override
    public List<Pedido> buscarPorIdCliente(Integer idCliente) {
        if (idCliente == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getCliente() != null && Objects.equals(p.getCliente().getId(), idCliente))
                .collect(Collectors.toList());
    }

    @Override
    public List<Pedido> buscarPorTotal(BigDecimal total) {
        if (total == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getTotal() != null && p.getTotal().compareTo(total) == 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<Pedido> buscarPorFecha(LocalDateTime fecha) {
        if (fecha == null) return Collections.emptyList();
        // Igualdad exacta a LocalDateTime (alineado con findByFecha de JPA)
        return listaPedidos.stream()
                .filter(p -> fecha.equals(p.getFecha()))
                .collect(Collectors.toList());
    }

    // ---------- Consultas avanzadas ----------
    @Override
    public List<Pedido> buscarPorRangoFechas(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getFecha() != null
                        && !p.getFecha().isBefore(desde)
                        && !p.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    @Override
    public List<Pedido> buscarPorRangoTotal(BigDecimal minimo, BigDecimal maximo) {
        if (minimo == null || maximo == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getTotal() != null
                        && p.getTotal().compareTo(minimo) >= 0
                        && p.getTotal().compareTo(maximo) <= 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<Pedido> buscarPorClienteYFechas(Integer idCliente, LocalDateTime desde, LocalDateTime hasta) {
        if (idCliente == null || desde == null || hasta == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getCliente() != null
                        && Objects.equals(p.getCliente().getId(), idCliente)
                        && p.getFecha() != null
                        && !p.getFecha().isBefore(desde)
                        && !p.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    // (Opcional) si tu IPedidoService lo define:
    @Override
    public List<Pedido> buscarPorEmpleado(Integer idEmpleado) {
        if (idEmpleado == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getEmpleado() != null && Objects.equals(p.getEmpleado().getClave(), idEmpleado))
                .collect(Collectors.toList());
    }

    // 🔹 NUEVO: pedidos por mesero (username o clave del mesero)
    @Override
    public List<Pedido> buscarPorMesero(String usernameMesero) {
        if (usernameMesero == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getEmpleado() != null
                        && usernameMesero.equalsIgnoreCase(p.getEmpleado().getClave()))
                .collect(Collectors.toList());
    }

    // 🔹 NUEVO: pedidos por mesero y rango de fechas
    @Override
    public List<Pedido> buscarPorMeseroYFechas(String usernameMesero,
                                                LocalDateTime desde,
                                                LocalDateTime hasta) {
        if (usernameMesero == null || desde == null || hasta == null) return Collections.emptyList();
        return listaPedidos.stream()
                .filter(p -> p.getEmpleado() != null
                        && usernameMesero.equalsIgnoreCase(p.getEmpleado().getClave())
                        && p.getFecha() != null
                        && !p.getFecha().isBefore(desde)
                        && !p.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    // ---------- Compatibilidad con Double ----------
    /** @deprecated Usa {@link #buscarPorTotal(BigDecimal)} */
    @Deprecated
    @Override
    public List<Pedido> buscarPorTotal(Double total) {
        if (total == null) return Collections.emptyList();
        return buscarPorTotal(BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public void actualizarTotal(Integer idPedido) {
        // Implementación pendiente (en memoria no hace nada por ahora)
    }

    // 🔹 Método añadido antes para cumplir con IPedidoService
    @Override
    public List<Pedido> listarPedidosDelMeseroActual() {
        // En esta implementación en memoria no tenemos contexto de usuario,
        // así que devolvemos todos los pedidos.
        // Más adelante se puede filtrar por el mesero logueado.
        return buscarTodosPedidos();
    }
}
