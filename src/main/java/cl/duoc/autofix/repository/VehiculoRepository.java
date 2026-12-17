package cl.duoc.autofix.repository;

import cl.duoc.autofix.dao.VehiculoDAO;
import cl.duoc.autofix.model.Vehiculo;

import java.util.List;

public class VehiculoRepository {

    private final VehiculoDAO vehiculoDAO;

    public VehiculoRepository(VehiculoDAO vehiculoDAO) {
        this.vehiculoDAO = vehiculoDAO;
    }

    public List<Vehiculo> obtenerTodos() {
        return vehiculoDAO.obtenerTodos();
    }

    public void guardar(Vehiculo vehiculo) {
        if (vehiculo.getId() == 0) {
            vehiculoDAO.insertar(vehiculo);
        } else {
            vehiculoDAO.actualizar(vehiculo);
        }
    }

    public void eliminar(int id) {
        vehiculoDAO.eliminar(id);
    }
}