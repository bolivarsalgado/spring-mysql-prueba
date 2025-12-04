package tec.bolivar.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tec.bolivar.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {


	    List<Producto> findByTipo(Integer tipo); // 👈 antes: findByTipoIgnoreCase(String)
	    List<Producto> findByNombreContainingIgnoreCase(String nombre);
	    List<Producto> findByPrecioGreaterThanEqual(Double precio);
	    List<Producto> findByPrecioLessThanEqual(Double precio);
	

	

    Page<Producto> findByTipoIgnoreCase(String tipo, Pageable pageable);
    Page<Producto> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
    Page<Producto> findByPrecioGreaterThanEqual(BigDecimal precio, Pageable pageable);
    Page<Producto> findByPrecioLessThanEqual(BigDecimal precio, Pageable pageable);
	
}
