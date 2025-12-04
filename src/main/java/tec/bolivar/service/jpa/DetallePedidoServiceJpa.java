package tec.bolivar.service.jpa;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import tec.bolivar.model.DetallePedido;
import tec.bolivar.repository.DetallePedidoRepository;
import tec.bolivar.service.IDetallePedidoService;



@Service
@Primary
public class DetallePedidoServiceJpa implements IDetallePedidoService {
    
    @Autowired
    private DetallePedidoRepository detalleRepo;
    
    @Override
    public List<DetallePedido> buscarTodosDetalles() {
        return detalleRepo.findAll();
    }
    
    @Override
    public DetallePedido buscarPorIdDetalle(Integer idDetalle) {
        return detalleRepo.findById(idDetalle).orElse(null);
    }
    
    @Override
    public void guardarDetalle(DetallePedido detallePedido) {
        detalleRepo.save(detallePedido);
    }
    
    @Override
    public void eliminarDetalle(Integer idDetalle) {
        detalleRepo.deleteById(idDetalle);
    }
    
    @Override
    public List<DetallePedido> buscarPorIdPedido(Integer idPedido) {
        return detalleRepo.findByIdPedido(idPedido);
    }
    
    @Override
    public List<DetallePedido> buscarPorIdProducto(Integer idProducto) {
        return detalleRepo.findByIdProducto(idProducto);
    }

	@Override
	public void eliminarPorIdPedido(Integer idPedido) {
		// TODO Auto-generated method stub
		
	}
}