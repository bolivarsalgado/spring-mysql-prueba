package tec.bolivar.service;



import java.util.List;

import tec.bolivar.model.Perfil;
import tec.bolivar.model.Usuario;


public interface IPerfilService {
    List<Perfil> buscarTodos();
    void guardar(Perfil perfil);
    void eliminar(Integer id);
    List<Perfil> buscarPorIds(List<Integer> ids);
    

}
