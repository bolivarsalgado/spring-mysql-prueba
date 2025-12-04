package tec.bolivar.service.implement;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Service;

import tec.bolivar.model.Producto;
import tec.bolivar.service.IProductoService;

@Service
public class ProductoServiceImpl implements IProductoService {

    private final List<Producto> listaProducto;
    private final AtomicInteger secuencia; // para generar IDs únicos

    public ProductoServiceImpl() {
        listaProducto = new LinkedList<>();
        secuencia = new AtomicInteger(0);

        // Agregar productos de ejemplo
        Producto producto1 = new Producto();
        producto1.setId(secuencia.incrementAndGet());
        producto1.setNombre("Pizza");
        producto1.setDescripcion("Pizza de peperoni");
        producto1.setPrecio(25.00);
        producto1.setTipo(2);
        producto1.setFotoProducto("pizza.jpeg");

        Producto producto2 = new Producto();
        producto2.setId(secuencia.incrementAndGet());
        producto2.setNombre("Tamales");
        producto2.setDescripcion("De pollo y de puerco");
        producto2.setPrecio(15.00);
        producto2.setTipo(2);
        producto2.setFotoProducto("tamales.jpeg");

        Producto producto3 = new Producto();
        producto3.setId(secuencia.incrementAndGet());
        producto3.setNombre("Micheladas");
        producto3.setDescripcion("Clasica y de mango");
        producto3.setPrecio(30.00);
        producto3.setTipo(2);
        producto3.setFotoProducto("micheladas.jpeg");

        listaProducto.add(producto1);
        listaProducto.add(producto2);
        listaProducto.add(producto3);
    }

    @Override
    public List<Producto> buscarTodosProducto() {
        return listaProducto;
    }

    @Override
    public Producto buscarPorIdProducto(Integer idProducto) {
        for (Producto pro : listaProducto) {
            if (idProducto.equals(pro.getId())) {
                return pro;
            }
        }
        return null;
    }

    @Override
    public void guardarProducto(Producto producto) {
        if (producto.getId() == null) {
            // Nuevo producto → generar id
            producto.setId(secuencia.incrementAndGet());
            listaProducto.add(producto);
        } else {
            // Editar producto existente → reemplazar en lista
            for (int i = 0; i < listaProducto.size(); i++) {
                if (listaProducto.get(i).getId().equals(producto.getId())) {
                    listaProducto.set(i, producto);
                    return;
                }
            }
            // Si no lo encontró, lo agrega como nuevo
            listaProducto.add(producto);
        }
    }



	@Override
	public List<Producto> buscarPorNombre(String nombre) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Producto> buscarPrecioMayorIgual(Double min) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Producto> buscarPrecioMenorIgual(Double max) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Producto> buscarPorTipo(Integer tipo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void eliminarPedido(Integer idPedido) {
		// TODO Auto-generated method stub
		
	}
}
