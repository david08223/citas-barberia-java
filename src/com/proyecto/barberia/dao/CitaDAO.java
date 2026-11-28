package com.proyecto.barberia.dao;

import com.proyecto.barberia.model.Cita;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    public boolean existeCruceBarbero(int idBarbero, Date fechaCita, Time horaCita) {
        String sql = "SELECT COUNT(*) FROM citas " +
                     "WHERE id_barbero = ? AND fecha_cita = ? AND hora_cita = ? " +
                     "AND LOWER(estado_cita) <> 'cancelada'";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBarbero);
            ps.setDate(2, fechaCita);
            ps.setTime(3, horaCita);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al validar disponibilidad del barbero: " + e.getMessage());
        }
        return false;
    }

    public boolean agendarCita(Cita cita) {
        if (existeCruceBarbero(cita.getIdBarbero(), cita.getFechaCita(), cita.getHoraCita())) {
            System.out.println("El barbero ya tiene una cita activa en esa fecha y hora.");
            return false;
        }

        String sql = "INSERT INTO citas (id_cliente, id_barbero, id_servicio, fecha_cita, hora_cita, estado_cita) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cita.getIdCliente());
            ps.setInt(2, cita.getIdBarbero());
            ps.setInt(3, cita.getIdServicio());
            ps.setDate(4, cita.getFechaCita());
            ps.setTime(5, cita.getHoraCita());
            ps.setString(6, cita.getEstadoCita());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al agendar cita: " + e.getMessage());
            return false;
        }
    }

    public List<Cita> listarCitas() {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT id_cita, id_cliente, id_barbero, id_servicio, fecha_cita, hora_cita, estado_cita " +
                     "FROM citas ORDER BY fecha_cita, hora_cita";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cita c = new Cita(
                    rs.getInt("id_cita"),
                    rs.getInt("id_cliente"),
                    rs.getInt("id_barbero"),
                    rs.getInt("id_servicio"),
                    rs.getDate("fecha_cita"),
                    rs.getTime("hora_cita"),
                    rs.getString("estado_cita")
                );
                lista.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar citas: " + e.getMessage());
        }
        return lista;
    }

    public Cita buscarPorId(int idCita) {
        String sql = "SELECT id_cita, id_cliente, id_barbero, id_servicio, fecha_cita, hora_cita, estado_cita " +
                     "FROM citas WHERE id_cita = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCita);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cita(
                        rs.getInt("id_cita"),
                        rs.getInt("id_cliente"),
                        rs.getInt("id_barbero"),
                        rs.getInt("id_servicio"),
                        rs.getDate("fecha_cita"),
                        rs.getTime("hora_cita"),
                        rs.getString("estado_cita")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar cita: " + e.getMessage());
        }
        return null;
    }

    public boolean actualizarCita(Cita cita) {
        String sql = "UPDATE citas SET fecha_cita = ?, hora_cita = ?, estado_cita = ? WHERE id_cita = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, cita.getFechaCita());
            ps.setTime(2, cita.getHoraCita());
            ps.setString(3, cita.getEstadoCita());
            ps.setInt(4, cita.getIdCita());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar cita: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarCita(int idCita) {
        String sql = "DELETE FROM citas WHERE id_cita = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCita);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar cita: " + e.getMessage());
            return false;
        }
    }
}