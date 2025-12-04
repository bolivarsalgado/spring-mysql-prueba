package tec.bolivar.service;

import java.util.List;
import java.util.Optional;
import tec.bolivar.model.Cliente;

public interface IClienteBusquedaService {

    Optional<Cliente> buscarPorNombreExacto(String nombre);
    List<Cliente> buscarPorNombreContiene(String cadena);

    Optional<Cliente> buscarPorEmailExacto(String email);
    List<Cliente> buscarPorDominioEmail(String dominio);

    List<Cliente> buscarPorRangoCredito(double min, double max);
    List<Cliente> buscarCreditoMayorA(double monto);

    List<Cliente> buscarDestacados(); // destacado = 1
    List<Cliente> buscarPorNombreYCreditoMayor(String nombre, double credito);

    List<Cliente> buscarSinImagen(); // fotocliente = "no_imagen.jpg"
    List<Cliente> buscarDestacadosConCreditoMayor(double credito);

    List<Cliente> top5PorCredito();
}
