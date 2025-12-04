package tec.bolivar.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import tec.bolivar.model.Cliente;
import tec.bolivar.repository.ClienteRepository;
import tec.bolivar.service.IClienteService;

@Service
@Primary
public class ClienteServiceJpa implements IClienteService {
	
	@Autowired
	private ClienteRepository clienteRepo;

	@Override
	public List<Cliente> buscarTodosCliente() {
		return clienteRepo.findAll();
	}
	
	

	@Override
	public Cliente buscarPorIdCliente(Integer idCliente) {
	Optional<Cliente> optional=clienteRepo.findById(idCliente);
	if(optional.isPresent()) {
		return optional.get();
		}
		return null;
	}

	@Override
	public void guardarCliente(Cliente cliente) {
		clienteRepo.save(cliente);
		
	}



	@Override
	public void eliminarPorId(Integer id) {
		if (clienteRepo.existsById(id)) {
			clienteRepo.deleteById(id);
		}

	}
	
	@Override
    public Cliente buscarPorUsername(String username) {
        return clienteRepo.findByUsername(username).orElse(null);
    }
}
