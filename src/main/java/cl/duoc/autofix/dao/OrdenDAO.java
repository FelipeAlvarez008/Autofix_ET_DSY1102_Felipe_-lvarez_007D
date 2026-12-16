package cl.duoc.autofix.dao;

import cl.duoc.autofix.model.OrdenTrabajo;
import cl.duoc.autofix.model.Vehiculo;

import java.util.List;
import java.util.Map;

public interface OrdenDAO {
    List<OrdenTrabajo> obtenerPorVehiculo(Vehiculo vehiculo);
    Map<Integer, Double> obtenerTotalesPorVehiculo();
    void insertar(OrdenTrabajo orden);
    void eliminar(int id);
}