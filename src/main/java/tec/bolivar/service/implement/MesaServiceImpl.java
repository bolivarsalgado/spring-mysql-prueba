package tec.bolivar.service.implement;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import tec.bolivar.model.Mesa;
import tec.bolivar.service.IMesaService;

@Service
public class MesaServiceImpl implements IMesaService {

    private final List<Mesa> lista = new LinkedList<>();
    private final AtomicInteger sec = new AtomicInteger(0);

    @Override
    public List<Mesa> buscarTodosMesa() {
        return new LinkedList<>(lista);
    }

    @Override
    public Mesa buscarPorIdMesa(Integer idMesa) {
        if (idMesa == null) return null;
        return lista.stream()
                .filter(m -> Objects.equals(m.getIdMesa(), idMesa))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Mesa guardarMesa(Mesa mesa) {
        if (mesa == null) return null;

        if (mesa.getIdMesa() == null) {
            mesa.setIdMesa(sec.incrementAndGet());
            lista.add(mesa);
        } else {
            // update simple
            eliminarMesa(mesa.getIdMesa());
            lista.add(mesa);
        }
        return mesa;
    }

    @Override
    public void eliminarMesa(int idMesa) {
        lista.removeIf(m -> Objects.equals(m.getIdMesa(), idMesa));
    }

    @Override
    public List<Mesa> buscarPorUbicacion(String ubicacion) {
        if (ubicacion == null || ubicacion.isBlank()) return List.of();
        String q = ubicacion.toLowerCase();
        return lista.stream()
                .filter(m -> m.getUbicacion() != null && m.getUbicacion().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    @Override
    public List<Mesa> buscarPorCapacidad(Integer capacidadMin) {
        if (capacidadMin == null) return List.of();
        return lista.stream()
                .filter(m -> m.getCapacidad() != null && m.getCapacidad() >= capacidadMin)
                .collect(Collectors.toList());
    }
}
