package cl.duoc.autofix.dao;

import cl.duoc.autofix.model.Auto;
import cl.duoc.autofix.model.Camioneta;
import cl.duoc.autofix.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class VehiculoBDDAO implements VehiculoDAO {

    private static final int TIPO_AUTO = 1;
    private static final int TIPO_CAMIONETA = 2;

    @Override
    public List<Vehiculo> obtenerTodos() {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id_vehiculo, id_tipo, patente, marca, modelo, detalle FROM vehiculo ORDER BY id_vehiculo DESC";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String patente = rs.getString("patente");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                String detalle = rs.getString("detalle");

                Vehiculo vehiculo;
                if (rs.getInt("id_tipo") == TIPO_AUTO) {
                    vehiculo = new Auto(patente, marca, modelo, detalle);
                } else {
                    vehiculo = new Camioneta(patente, marca, modelo, detalle);
                }
                vehiculo.setId(rs.getInt("id_vehiculo"));
                lista.add(vehiculo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los vehículos.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Vehiculo vehiculo) {
        String sql = "INSERT INTO vehiculo (id_tipo, patente, marca, modelo, detalle) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            cargarDatos(ps, vehiculo);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un vehículo con esa patente.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el vehículo.", e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) {
        String sql = "UPDATE vehiculo SET id_tipo = ?, patente = ?, marca = ?, modelo = ?, detalle = ? WHERE id_vehiculo = ?";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            cargarDatos(ps, vehiculo);
            ps.setInt(6, vehiculo.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el vehículo.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un vehículo con esa patente.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el vehículo.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM vehiculo WHERE id_vehiculo = ?";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el vehículo.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el vehículo.", e);
        }
    }

    private void cargarDatos(PreparedStatement ps, Vehiculo vehiculo) throws SQLException {
        ps.setInt(1, vehiculo instanceof Auto ? TIPO_AUTO : TIPO_CAMIONETA);
        ps.setString(2, vehiculo.getPatente());
        ps.setString(3, vehiculo.getMarca());
        ps.setString(4, vehiculo.getModelo());
        ps.setString(5, vehiculo.getDetalle());
    }
}