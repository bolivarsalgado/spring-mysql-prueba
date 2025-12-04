package tec.bolivar.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import tec.bolivar.model.Pedido;


public interface IPedidoService {

	 // ---------- CRUD ----------
    List<Pedido> buscarTodosPedidos();
    Pedido buscarPorIdPedido(Integer idPedido);
    Pedido guardarPedido(Pedido pedido);
    void eliminarPedido(Integer idPedido);
    void actualizarTotal(Integer idPedido);


    List<Pedido> buscarPorIdCliente(Integer idCliente);
    List<Pedido> buscarPorTotal(BigDecimal total);
    List<Pedido> buscarPorFecha(LocalDateTime fecha);


    @Deprecated
    List<Pedido> buscarPorTotal(Double total);


    List<Pedido> buscarPorRangoFechas(LocalDateTime desde, LocalDateTime hasta);
    List<Pedido> buscarPorRangoTotal(BigDecimal minimo, BigDecimal maximo);
    List<Pedido> buscarPorClienteYFechas(Integer idCliente, LocalDateTime desde, LocalDateTime hasta);
    List<Pedido> buscarPorEmpleado(Integer idEmpleado); // si tu controller lo usa
    List<Pedido> buscarPorMesero(String username);

    List<Pedido> buscarPorMeseroYFechas(String username, LocalDateTime desde, LocalDateTime hasta);
    List<Pedido> listarPedidosDelMeseroActual();

}