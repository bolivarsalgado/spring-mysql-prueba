package tec.bolivar.service;

import java.util.List;

import tec.bolivar.model.Cliente;

public interface IClienteService {
	
	List<Cliente> buscarTodosCliente();
	
	Cliente buscarPorIdCliente( Integer idCliente);
	
	void guardarCliente(Cliente cliente);
	
	void eliminarPorId(Integer id);
	
	 Cliente buscarPorUsername(String username);

}
