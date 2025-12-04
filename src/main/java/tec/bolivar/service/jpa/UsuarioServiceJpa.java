package tec.bolivar.service.jpa;


import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tec.bolivar.model.Usuario;
import tec.bolivar.repository.UsuarioRepository;
import tec.bolivar.service.IUsuarioService;

@Service
public class UsuarioServiceJpa implements IUsuarioService {

    @Autowired
    private UsuarioRepository repoUsuarios;

    @Override
    public List<Usuario> buscarTodos() {
        return repoUsuarios.findAll();
    }

    @Override
    public void guardar(Usuario usuario) {
        repoUsuarios.save(usuario);
    }

    @Override
    public void eliminar(Integer id) {
        repoUsuarios.deleteById(id);
    }

    @Override
    public Usuario buscarPorId(Integer id) {
        Optional<Usuario> optional = repoUsuarios.findById(id);
        return optional.orElse(null);
    }
}
