package cl.lentesur.lente_sur.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import cl.lentesur.lente_sur.config.ConexionBD;
import cl.lentesur.lente_sur.model.Camara;
import cl.lentesur.lente_sur.model.Equipo;
import cl.lentesur.lente_sur.model.Luz;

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

            if (psEquipo.executeUpdate() == 0) {
                return false;
            }

            int idGenerado = equipo.getIdEquipo();
            try (ResultSet keys = psEquipo.getGeneratedKeys()) {
                if (keys.next()) {
                    idGenerado = keys.getInt(1);
                }
            }

            if (equipo instanceof Camara camara) {
                String sqlCamara = "INSERT INTO camaras (id_equipo, cantidad_lentes, tipo_camara) VALUES (?, ?, ?)";
                try (PreparedStatement psCamara = conn.prepareStatement(sqlCamara)) {
                    psCamara.setInt(1, idGenerado);
                    psCamara.setInt(2, camara.getCantidadLentes());
                    psCamara.setString(3, camara.getTipoCamara());
                    return psCamara.executeUpdate() > 0;
                }
            }

            if (equipo instanceof Luz luz) {
                String sqlLuz = "INSERT INTO luces (id_equipo, potencia_watts, temperatura_color_k) VALUES (?, ?, ?)";
                try (PreparedStatement psLuz = conn.prepareStatement(sqlLuz)) {
                    psLuz.setInt(1, idGenerado);
                    psLuz.setInt(2, luz.getPotenciaWatts());
                    psLuz.setInt(3, luz.getTemperaturaColorK());
                    return psLuz.executeUpdate() > 0;
                }
            }

            return true;
        }
    }

    @Override
    public List<Equipo> listarTodos() throws SQLException {
        String sql = "SELECT e.id_equipo, e.codigo, e.marca, e.modelo, e.anio, e.precio_base, " +
                "e.estado, e.tipo_equipo, e.id_cliente, " +
                "c.cantidad_lentes, c.tipo_camara, " +
                "l.potencia_watts, l.temperatura_color_k " +
                "FROM equipos e " +
                "LEFT JOIN camaras c ON e.id_equipo = c.id_equipo " +
                "LEFT JOIN luces l ON e.id_equipo = l.id_equipo " +
                "ORDER BY e.id_equipo";
        List<Equipo> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String tipo = rs.getString("tipo_equipo");
                if ("LUZ".equalsIgnoreCase(tipo)) {
                    lista.add(new Luz(
                            rs.getInt("id_equipo"),
                            rs.getString("codigo"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getInt("anio"),
                            rs.getDouble("precio_base"),
                            rs.getString("estado"),
                            rs.getInt("id_cliente"),
                            rs.getInt("potencia_watts"),
                            rs.getInt("temperatura_color_k")
                    ));
                } else {
                    lista.add(new Camara(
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
                    ));
                }
            }
        }
        return lista;
    }

    @Override
    public List<Camara> listarCamaras() throws SQLException {
        List<Camara> lista = new ArrayList<>();
        for (Equipo eq : listarTodos()) {
            if (eq instanceof Camara camara) {
                lista.add(camara);
            }
        }
        return lista;
    }

    @Override
    public boolean actualizar(Equipo equipo) throws SQLException {
        String sqlEquipo = "UPDATE equipos SET codigo = ?, marca = ?, modelo = ?, anio = ?, " +
                "precio_base = ?, estado = ?, id_cliente = ? WHERE id_equipo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psEquipo = conn.prepareStatement(sqlEquipo)) {

            psEquipo.setString(1, equipo.getCodigo());
            psEquipo.setString(2, equipo.getMarca());
            psEquipo.setString(3, equipo.getModelo());
            psEquipo.setInt(4, equipo.getAnio());
            psEquipo.setDouble(5, equipo.getPrecioBase());
            psEquipo.setString(6, equipo.getEstado());
            psEquipo.setInt(7, equipo.getIdCliente());
            psEquipo.setInt(8, equipo.getIdEquipo());

            int filasEquipo = psEquipo.executeUpdate();

            if (equipo instanceof Camara camara) {
                String sqlCamara = "UPDATE camaras SET cantidad_lentes = ?, tipo_camara = ? WHERE id_equipo = ?";
                try (PreparedStatement psCamara = conn.prepareStatement(sqlCamara)) {
                    psCamara.setInt(1, camara.getCantidadLentes());
                    psCamara.setString(2, camara.getTipoCamara());
                    psCamara.setInt(3, camara.getIdEquipo());
                    return (filasEquipo + psCamara.executeUpdate()) > 0;
                }
            }

            if (equipo instanceof Luz luz) {
                String sqlLuz = "UPDATE luces SET potencia_watts = ?, temperatura_color_k = ? WHERE id_equipo = ?";
                try (PreparedStatement psLuz = conn.prepareStatement(sqlLuz)) {
                    psLuz.setInt(1, luz.getPotenciaWatts());
                    psLuz.setInt(2, luz.getTemperaturaColorK());
                    psLuz.setInt(3, luz.getIdEquipo());
                    return (filasEquipo + psLuz.executeUpdate()) > 0;
                }
            }

            return filasEquipo > 0;
        }
    }

    @Override
    public boolean actualizarCamara(Camara camara) throws SQLException {
        return actualizar((Equipo) camara);
    }

    @Override
    public boolean eliminar(int idEquipo) throws SQLException {
        String sqlCamara = "DELETE FROM camaras WHERE id_equipo = ?";
        String sqlLuz = "DELETE FROM luces WHERE id_equipo = ?";
        String sqlEquipo = "DELETE FROM equipos WHERE id_equipo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement psCamara = conn.prepareStatement(sqlCamara);
             PreparedStatement psLuz = conn.prepareStatement(sqlLuz);
             PreparedStatement psEquipo = conn.prepareStatement(sqlEquipo)) {

            psCamara.setInt(1, idEquipo);
            psCamara.executeUpdate();

            psLuz.setInt(1, idEquipo);
            psLuz.executeUpdate();

            psEquipo.setInt(1, idEquipo);
            return psEquipo.executeUpdate() > 0;
        }
    }
}