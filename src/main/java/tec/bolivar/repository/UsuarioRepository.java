package tec.bolivar.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tec.bolivar.model.Usuario;


public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
}
