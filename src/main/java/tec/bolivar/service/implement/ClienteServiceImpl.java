package tec.bolivar.service.implement;

import java.util.LinkedList;
import java.util.List;

import org.springframework.stereotype.Service;

import tec.bolivar.model.Cliente;
import tec.bolivar.service.IClienteService;

@Service
public class ClienteServiceImpl implements IClienteService {

    private final List<Cliente> listaCliente;

    public ClienteServiceImpl() {
        listaCliente = new LinkedList<>();

        Cliente cliente1 = new Cliente();
        cliente1.setId(1);
        cliente1.setNombre("bolivar");
        cliente1.setApellidos("Salgado");
        cliente1.setEmail("papihercules@gmail.com");
        cliente1.setCredito(200.12);
        cliente1.setTelefono("7321048791");
        cliente1.setDestacado(1);
        cliente1.setFotocliente("cubo.png");

        Cliente cliente2 = new Cliente();
        cliente2.setId(2); // <-- ID ÚNICO
        cliente2.setNombre("MARIA");
        cliente2.setApellidos("ZAVALA");
        cliente2.setEmail("ODIAMEMAS16@gmail.com");
        cliente2.setCredito(252.12);
        cliente2.setTelefono("73255551");
        cliente2.setDestacado(2);
        cliente2.setFotocliente("logo2.png");

        Cliente cliente3 = new Cliente();
        cliente3.setId(3); // <-- ID ÚNICO
        cliente3.setNombre("axel");
        cliente3.setApellidos("garcia");
        cliente3.setEmail("princes@gmail.com");
        cliente3.setCredito(500.12);
        cliente3.setTelefono("732595791");
        cliente3.setDestacado(3);
        cliente3.setFotocliente("store.png");

        listaCliente.add(cliente1);
        listaCliente.add(cliente2);
        listaCliente.add(cliente3);
    }

    @Override
    public List<Cliente> buscarTodosCliente() {
        return listaCliente;
    }

    @Override
    public Cliente buscarPorIdCliente(Integer idCliente) {
        if (idCliente == null) return null;
        for (Cliente cli : listaCliente) {
            if (idCliente.equals(cli.getId())) { // <-- equals en vez de ==
                return cli;
            }
        }
        return null;
    }

    @Override
    public void guardarCliente(Cliente cliente) {
        listaCliente.add(cliente);
    }

    @Override
    public void eliminarPorId(Integer id) {
        // TODO Auto-generated method stub
    }

    // 🔹 Método añadido para cumplir con IClienteService
    @Override
    public Cliente buscarPorUsername(String username) {
        if (username == null) return null;
        // Aquí asumimos que el "username" se relaciona con el email del cliente
        for (Cliente cli : listaCliente) {
            if (username.equalsIgnoreCase(cli.getEmail())) {
                return cli;
            }
        }
        return null;
    }
}
