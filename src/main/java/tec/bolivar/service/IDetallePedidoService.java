package tec.bolivar.service;

import java.util.List;

import tec.bolivar.model.DetallePedido;



public interface IDetallePedidoService {
    List<DetallePedido> buscarTodosDetalles();
    DetallePedido buscarPorIdDetalle(Integer idDetalle);
    void guardarDetalle(DetallePedido detallePedido);
    void eliminarDetalle(Integer idDetalle);
    List<DetallePedido> buscarPorIdPedido(Integer idPedido);
    List<DetallePedido> buscarPorIdProducto(Integer idProducto);
    void eliminarPorIdPedido(Integer idPedido);
}
