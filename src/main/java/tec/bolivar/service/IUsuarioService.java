package tec.bolivar.service;

import java.util.List;

import tec.bolivar.model.Usuario;


public interface IUsuarioService {
    List<Usuario> buscarTodos();
    void guardar(Usuario usuario);
    void eliminar(Integer id);
    Usuario buscarPorId(Integer id);
}
