package tec.bolivar.service.jpa;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import tec.bolivar.model.Mesa;
import tec.bolivar.repository.MesaRepository;
import tec.bolivar.service.IMesaService;

@Service
@Primary
public class MesaServiceJpa implements IMesaService {

    private final MesaRepository mesaRepo;

    public MesaServiceJpa(MesaRepository mesaRepo) {
        this.mesaRepo = mesaRepo;
    }

    @Override
    public List<Mesa> buscarTodosMesa() {
        return mesaRepo.findAll();
    }

    @Override
    public Mesa buscarPorIdMesa(Integer idMesa) {
        if (idMesa == null) return null;
        return mesaRepo.findById(idMesa).orElse(null);
    }

    @Override
    public Mesa guardarMesa(Mesa mesa) {
        return mesaRepo.save(mesa);
    }

    @Override
    public void eliminarMesa(int idMesa) {
        mesaRepo.deleteById(idMesa);
    }

    @Override
    public List<Mesa> buscarPorUbicacion(String ubicacion) {
        if (ubicacion == null || ubicacion.isBlank()) return List.of();
        return mesaRepo.findByUbicacionContainingIgnoreCase(ubicacion);
    }

    @Override
    public List<Mesa> buscarPorCapacidad(Integer capacidadMin) {
        if (capacidadMin == null) return List.of();
        return mesaRepo.findByCapacidadGreaterThanEqual(capacidadMin);
    }
}
