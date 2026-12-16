package cl.duoc.autofix.dao;

import cl.duoc.autofix.model.OrdenTrabajo;
import cl.duoc.autofix.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdenBDDAO implements OrdenDAO {

    @Override
    public List<OrdenTrabajo> obtenerPorVehiculo(Vehiculo vehiculo) {
        List<OrdenTrabajo> lista = new ArrayList<>();
        String sql = "SELECT id_orden, mecanico, descripcion, descuento, total_final FROM orden_trabajo WHERE id_vehiculo = ? ORDER BY id_orden DESC";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, vehiculo.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double descuento = rs.getDouble("descuento");
                    double montoOrden = OrdenTrabajo.calcularMontoOrden(rs.getDouble("total_final"), descuento);

                    OrdenTrabajo orden = new OrdenTrabajo(vehiculo, rs.getString("mecanico"),
                            rs.getString("descripcion"), montoOrden, descuento);
                    orden.setId(rs.getInt("id_orden"));
                    lista.add(orden);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar las órdenes.", e);
        }
        return lista;
    }

    @Override
    public Map<Integer, Double> obtenerTotalesPorVehiculo() {
        Map<Integer, Double> totales = new HashMap<>();
        String sql = "SELECT id_vehiculo, SUM(total_final) AS total FROM orden_trabajo GROUP BY id_vehiculo";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                totales.put(rs.getInt("id_vehiculo"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron calcular los totales.", e);
        }
        return totales;
    }

    @Override
    public void insertar(OrdenTrabajo orden) {
        String sql = "INSERT INTO orden_trabajo (id_vehiculo, mecanico, descripcion, descuento, total_final) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, orden.getVehiculo().getId());
            ps.setString(2, orden.getMecanico());
            ps.setString(3, orden.getDescripcion());
            ps.setDouble(4, orden.getDescuento());
            ps.setDouble(5, orden.getTotalFinal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar la orden.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM orden_trabajo WHERE id_orden = ?";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la orden.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la orden.", e);
        }
    }
}