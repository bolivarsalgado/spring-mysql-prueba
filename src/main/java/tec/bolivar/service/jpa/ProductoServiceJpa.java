package tec.bolivar.service.jpa;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;   // 👈 import clave
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tec.bolivar.model.Producto;
import tec.bolivar.repository.ProductoRepository;
import tec.bolivar.service.IProductoService;

@Service
@Primary  // 👈 esta implementación se elegirá por defecto
public class ProductoServiceJpa implements IProductoService {

    @Autowired
    private ProductoRepository repo;

    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarTodosProducto() {
        return repo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Producto buscarPorIdProducto(Integer idProducto) {
        if (idProducto == null) return null;
        return repo.findById(idProducto).orElse(null);
    }

    @Override
    @Transactional
    public void guardarProducto(Producto producto) {
        repo.save(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarPorTipo(Integer tipo) {
        if (tipo == null) return List.of();
        return repo.findByTipo(tipo);
    }


    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) return List.of();
        return repo.findByNombreContainingIgnoreCase(nombre.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarPrecioMayorIgual(Double min) {
        if (min == null) return List.of();
        return repo.findByPrecioGreaterThanEqual(min);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarPrecioMenorIgual(Double max) {
        if (max == null) return List.of();
        return repo.findByPrecioLessThanEqual(max);
    }

	@Override
	public void eliminarPedido(Integer idPedido) {
		// TODO Auto-generated method stub
		
	}
}
