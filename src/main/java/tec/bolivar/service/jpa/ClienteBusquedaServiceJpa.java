package tec.bolivar.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import tec.bolivar.model.Cliente;
import tec.bolivar.repository.ClienteRepository;
import tec.bolivar.service.IClienteBusquedaService;

@Service
public class ClienteBusquedaServiceJpa implements IClienteBusquedaService {

    private final ClienteRepository repo;

    public ClienteBusquedaServiceJpa(ClienteRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<Cliente> buscarPorNombreExacto(String nombre) {
        return repo.findByNombre(nombre);
    }

    @Override
    public List<Cliente> buscarPorNombreContiene(String cadena) {
        return repo.findByNombreContaining(cadena);
    }

    @Override
    public Optional<Cliente> buscarPorEmailExacto(String email) {
        return repo.findByEmail(email);
    }

    @Override
    public List<Cliente> buscarPorDominioEmail(String dominio) {
        return repo.findByEmailEndingWith(dominio);
    }

    @Override
    public List<Cliente> buscarPorRangoCredito(double min, double max) {
        return repo.findByCreditoBetween(min, max);
    }

    @Override
    public List<Cliente> buscarCreditoMayorA(double monto) {
        return repo.findByCreditoGreaterThan(monto);
    }

    @Override
    public List<Cliente> buscarDestacados() {
        return repo.findByDestacado(1);
    }

    @Override
    public List<Cliente> buscarPorNombreYCreditoMayor(String nombre, double credito) {
        return repo.findByNombreAndCreditoGreaterThan(nombre, credito);
    }

    @Override
    public List<Cliente> buscarSinImagen() {
        return repo.findByFotocliente("no_imagen.jpg");
    }

    @Override
    public List<Cliente> buscarDestacadosConCreditoMayor(double credito) {
        return repo.findByDestacadoAndCreditoGreaterThan(1, credito);
    }

    @Override
    public List<Cliente> top5PorCredito() {
        return repo.findTop5ByOrderByCreditoDesc();
    }
}
