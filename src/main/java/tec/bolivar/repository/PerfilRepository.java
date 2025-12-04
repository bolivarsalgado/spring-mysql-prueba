package tec.bolivar.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tec.bolivar.model.Perfil;


public interface PerfilRepository extends JpaRepository<Perfil, Integer> {
}
