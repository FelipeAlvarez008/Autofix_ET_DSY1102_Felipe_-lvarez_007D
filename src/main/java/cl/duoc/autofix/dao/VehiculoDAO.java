package cl.duoc.autofix.dao;

import cl.duoc.autofix.model.Vehiculo;

import java.util.List;

public interface VehiculoDAO {
    List<Vehiculo> obtenerTodos();
    void insertar(Vehiculo vehiculo);
    void actualizar(Vehiculo vehiculo);
    void eliminar(int id);
}