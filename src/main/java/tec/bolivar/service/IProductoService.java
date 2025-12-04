package tec.bolivar.service;

import java.util.List;
import tec.bolivar.model.Producto;

public interface IProductoService {

    List<Producto> buscarTodosProducto();

    Producto buscarPorIdProducto(Integer idProducto);

    void guardarProducto(Producto producto);

    // ===== Búsquedas opción A =====
    List<Producto> buscarPorTipo(Integer tipo);
    List<Producto> buscarPorNombre(String nombre);
    List<Producto> buscarPrecioMayorIgual(Double min);
    List<Producto> buscarPrecioMenorIgual(Double max);
    void eliminarPedido(Integer idPedido);
}
