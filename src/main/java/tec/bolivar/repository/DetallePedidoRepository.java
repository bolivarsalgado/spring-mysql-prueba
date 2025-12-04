package tec.bolivar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tec.bolivar.model.DetallePedido;



public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {
	
	List<DetallePedido> findByIdPedido(Integer idPedido);
	List<DetallePedido> findByIdProducto(Integer idProducto);

}