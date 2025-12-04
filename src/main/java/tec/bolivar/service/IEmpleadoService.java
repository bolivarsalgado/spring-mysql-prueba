package tec.bolivar.service;

import java.util.List;
import tec.bolivar.model.Empleado;
import tec.bolivar.model.Puesto;

public interface IEmpleadoService {

    // 🔹 Listar todos los empleados
    List<Empleado> listar();

    // 🔹 Buscar por clave (ID principal)
    Empleado buscarPorClave(String clave);

    // 🔹 Guardar o actualizar empleado
    Empleado guardarEmpleado(Empleado empleado);

    // 🔹 Eliminar empleado por clave
    void eliminarEmpleado(String clave);

    // 🔹 NUEVO: Buscar por puesto específico (COCINERO, MESERO o RECEPCIONISTA)
    List<Empleado> buscarPorPuesto(Puesto puesto);

    // 🔹 NUEVO: Buscar por nombre y puesto (ambos opcionales)


	List<Empleado> buscarPorNombreYPuesto(String nombre, Puesto puesto);


}
