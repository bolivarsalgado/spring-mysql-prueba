package tec.bolivar.service;

import java.util.List;

import tec.bolivar.model.Mesa;

public interface IMesaService {

    List<Mesa> buscarTodosMesa();

    Mesa buscarPorIdMesa(Integer idMesa);

    Mesa guardarMesa(Mesa mesa);

    void eliminarMesa(int idMesa);

    List<Mesa> buscarPorUbicacion(String ubicacion);

    List<Mesa> buscarPorCapacidad(Integer capacidadMin);
}
