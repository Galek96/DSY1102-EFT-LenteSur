package cl.lentesur.lente_sur.dao;

import cl.lentesur.lente_sur.config.ConexionBD;
import cl.lentesur.lente_sur.model.Camara;
import cl.lentesur.lente_sur.model.Equipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO {

    @Override
    public boolean insertar(Equipo equipo) throws SQLException {
        String sqlEquipo = "INSERT INTO equipos (codigo, marca, modelo, anio, precio_base, estado, tipo_equipo, id_cliente) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psEquipo = conn.prepareStatement(sqlEquipo, Statement.RETURN_GENERATED_KEYS)) {

            psEquipo.setString(1, equipo.getCodigo());
            psEquipo.setString(2, equipo.getMarca());
            psEquipo.setString(3, equipo.getModelo());
            psEquipo.setInt(4, equipo.getAnio());
            psEquipo.setDouble(5, equipo.getPrecioBase());
            psEquipo.setString(6, equipo.getEstado());
            psEquipo.setString(7, equipo.getTipoEquipo());
            psEquipo.setInt(8, equipo.getIdCliente());

            int filasEquipo = psEquipo.executeUpdate();
            if (filasEquipo == 0) {
                return false;
            }

            if (equipo instanceof Camara camara) {
                int idGenerado = 0;
                try (ResultSet keys = psEquipo.getGeneratedKeys()) {
                    if (keys.next()) {
                        idGenerado = keys.getInt(1);
                    }
                }

                String sqlCamara = "INSERT INTO camaras (id_equipo, cantidad_lentes, tipo_camara) VALUES (?, ?, ?)";
                try (PreparedStatement psCamara = conn.prepareStatement(sqlCamara)) {
                    psCamara.setInt(1, idGenerado > 0 ? idGenerado : camara.getIdEquipo());
                    psCamara.setInt(2, camara.getCantidadLentes());
                    psCamara.setString(3, camara.getTipoCamara());
                    return psCamara.executeUpdate() > 0;
                }
            }

            return true;
        }
    }

    @Override
    public List<Camara> listarCamaras() throws SQLException {
        String sql = "SELECT e.id_equipo, e.codigo, e.marca, e.modelo, e.anio, e.precio_base, " +
                "e.estado, e.id_cliente, c.cantidad_lentes, c.tipo_camara " +
                "FROM equipos e INNER JOIN camaras c ON e.id_equipo = c.id_equipo";
        List<Camara> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Camara camara = new Camara(
                        rs.getInt("id_equipo"),
                        rs.getString("codigo"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("anio"),
                        rs.getDouble("precio_base"),
                        rs.getString("estado"),
                        rs.getInt("id_cliente"),
                        rs.getInt("cantidad_lentes"),
                        rs.getString("tipo_camara")
                );
                lista.add(camara);
            }
        }
        return lista;
    }

    @Override
    public boolean actualizarCamara(Camara camara) throws SQLException {
        String sqlEquipo = "UPDATE equipos SET codigo = ?, marca = ?, modelo = ?, anio = ?, " +
                "precio_base = ?, estado = ?, id_cliente = ? WHERE id_equipo = ?";
        String sqlCamara = "UPDATE camaras SET cantidad_lentes = ?, tipo_camara = ? WHERE id_equipo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psEquipo = conn.prepareStatement(sqlEquipo);
             PreparedStatement psCamara = conn.prepareStatement(sqlCamara)) {

            psEquipo.setString(1, camara.getCodigo());
            psEquipo.setString(2, camara.getMarca());
            psEquipo.setString(3, camara.getModelo());
            psEquipo.setInt(4, camara.getAnio());
            psEquipo.setDouble(5, camara.getPrecioBase());
            psEquipo.setString(6, camara.getEstado());
            psEquipo.setInt(7, camara.getIdCliente());
            psEquipo.setInt(8, camara.getIdEquipo());

            int filasEquipo = psEquipo.executeUpdate();

            psCamara.setInt(1, camara.getCantidadLentes());
            psCamara.setString(2, camara.getTipoCamara());
            psCamara.setInt(3, camara.getIdEquipo());

            int filasCamara = psCamara.executeUpdate();
            return (filasEquipo + filasCamara) > 0;
        }
    }

    @Override
    public boolean eliminar(int idEquipo) throws SQLException {
        String sqlCamara = "DELETE FROM camaras WHERE id_equipo = ?";
        String sqlEquipo = "DELETE FROM equipos WHERE id_equipo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psCamara = conn.prepareStatement(sqlCamara);
             PreparedStatement psEquipo = conn.prepareStatement(sqlEquipo)) {

            psCamara.setInt(1, idEquipo);
            psCamara.executeUpdate();

            psEquipo.setInt(1, idEquipo);
            return psEquipo.executeUpdate() > 0;
        }
    }
}