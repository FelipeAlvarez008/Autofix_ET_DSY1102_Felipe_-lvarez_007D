package cl.duoc.autofix.repository;

import cl.duoc.autofix.dao.OrdenDAO;
import cl.duoc.autofix.model.OrdenTrabajo;
import cl.duoc.autofix.model.Vehiculo;

import java.util.List;
import java.util.Map;

public class OrdenRepository {

    private final OrdenDAO ordenDAO;

    public OrdenRepository(OrdenDAO ordenDAO) {
        this.ordenDAO = ordenDAO;
    }

    public List<OrdenTrabajo> obtenerPorVehiculo(Vehiculo vehiculo) {
        return ordenDAO.obtenerPorVehiculo(vehiculo);
    }

    public Map<Integer, Double> obtenerTotalesPorVehiculo() {
        return ordenDAO.obtenerTotalesPorVehiculo();
    }

    public void registrar(OrdenTrabajo orden) {
        ordenDAO.insertar(orden);
    }

    public void eliminar(int id) {
        ordenDAO.eliminar(id);
    }
}