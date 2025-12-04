package tec.bolivar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tec.bolivar.model.Mesa;

public interface MesaRepository extends JpaRepository<Mesa, Integer> {

    List<Mesa> findByUbicacionContainingIgnoreCase(String ubicacion);

    List<Mesa> findByCapacidadGreaterThanEqual(Integer capacidad);
}
