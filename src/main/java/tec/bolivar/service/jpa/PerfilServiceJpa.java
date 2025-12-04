package tec.bolivar.service.jpa;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tec.bolivar.model.Perfil;
import tec.bolivar.repository.PerfilRepository;
import tec.bolivar.service.IPerfilService;

@Service
public class PerfilServiceJpa implements IPerfilService {

    @Autowired
    private PerfilRepository repoPerfiles;

    @Override
    public List<Perfil> buscarTodos() {
        return repoPerfiles.findAll();
    }

    @Override
    public void guardar(Perfil perfil) {
        repoPerfiles.save(perfil);
    }

    @Override
    public void eliminar(Integer id) {
        repoPerfiles.deleteById(id);
    }

    @Override
    public List<Perfil> buscarPorIds(List<Integer> ids) {
        return repoPerfiles.findAllById(ids);
    }
    
    
}
