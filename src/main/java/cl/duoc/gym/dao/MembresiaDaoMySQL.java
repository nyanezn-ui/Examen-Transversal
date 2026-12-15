package cl.duoc.gym.dao;

import cl.duoc.gym.config.ConexionBD;
import cl.duoc.gym.model.Membresia;
import cl.duoc.gym.model.MembresiaBasica;
import cl.duoc.gym.model.MembresiaPremium;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MembresiaDaoMySQL implements MembresiaDAO {

    @Override
    public List<Membresia> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT m.id_membresia, m.codigo, m.tipo_membresia, " +
                "m.precio_base, m.duracion_meses, m.activa, " +
                "m.costo_matricula, m.incluye_entrenador, m.id_socio " +
                "FROM membresias m " +
                "INNER JOIN socios s " +
                "ON m.id_socio = s.id_socio " +
                "ORDER BY m.id_membresia";

        List<Membresia> membresias = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String tipo = rs.getString("tipo_membresia");
                Membresia membresia;

                if ("BASICA".equalsIgnoreCase(tipo)) {
                    membresia = new MembresiaBasica(
                            rs.getString("codigo"),
                            rs.getDouble("precio_base"),
                            rs.getInt("duracion_meses"),
                            rs.getBoolean("activa"),
                            rs.getInt("id_socio"),
                            rs.getDouble("costo_matricula")
                    );
                } else if ("PREMIUM".equalsIgnoreCase(tipo)) {
                    membresia = new MembresiaPremium(
                            rs.getString("codigo"),
                            rs.getDouble("precio_base"),
                            rs.getInt("duracion_meses"),
                            rs.getBoolean("activa"),
                            rs.getInt("id_socio"),
                            rs.getBoolean("incluye_entrenador")
                    );
                } else {
                    throw new PersistenciaException("Tipo de membresía desconocido: " + tipo);
                }

                membresia.setId(rs.getInt("id_membresia"));
                membresias.add(membresia);
            }
            return membresias;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar las membresías: "
                    + e.getMessage(), e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Membresia m) throws SQLException {
        ps.setString(1, m.getCodigo());
        ps.setDouble(3, m.getPrecioBase());
        ps.setInt(4, m.getDuracionMeses());
        ps.setBoolean(5, m.isActiva());
        ps.setInt(8, m.getIdSocio());

        if (m instanceof MembresiaBasica basica) {
            ps.setString(2, "BASICA");
            ps.setDouble(6, basica.getCostoMatricula());
            ps.setNull(7, Types.BOOLEAN);
        } else if (m instanceof MembresiaPremium premium) {
            ps.setString(2, "PREMIUM");
            ps.setNull(6, Types.DOUBLE);
            ps.setBoolean(7, premium.isIncluyeEntrenador());
        } else {
            throw new SQLException("Tipo de membresía no soportado.");
        }
    }

    @Override
    public void insertar(Membresia membresia) throws PersistenciaException {
        String sql = "INSERT INTO membresias " +
                "(codigo, tipo_membresia, precio_base, duracion_meses, " +
                "activa, costo_matricula, incluye_entrenador, id_socio) " +
                "VALUES (?,?,?,?,?,?,?,?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            cargarParametros(ps, membresia);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    membresia.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar la membresía: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Membresia membresia) throws PersistenciaException {
        if (membresia.getId() <= 0) {
            throw new PersistenciaException("Identificador inválido para actualizar.");
        }
        String sql = "UPDATE membresias SET " +
                "codigo=?, tipo_membresia=?, precio_base=?, duracion_meses=?, " +
                "activa=?, costo_matricula=?, incluye_entrenador=?, id_socio=? " +
                "WHERE id_membresia=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            cargarParametros(ps, membresia);
            ps.setInt(9, membresia.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la membresía: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }
        String sql = "DELETE FROM membresias WHERE id_membresia=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la membresía: "
                    + e.getMessage(), e);
        }
    }


    public void eliminarSocio(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }
        String sql = "DELETE FROM socio WHERE id_socio=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la membresía: "
                    + e.getMessage(), e);
        }
    }
}