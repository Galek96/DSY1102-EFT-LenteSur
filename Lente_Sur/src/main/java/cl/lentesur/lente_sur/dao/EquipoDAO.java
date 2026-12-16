package cl.lentesur.lente_sur.dao;

import java.sql.SQLException;
import java.util.List;

import cl.lentesur.lente_sur.model.Camara;
import cl.lentesur.lente_sur.model.Equipo;

public interface EquipoDAO {
    boolean insertar(Equipo equipo) throws SQLException;
    List<Equipo> listarTodos() throws SQLException;
    List<Camara> listarCamaras() throws SQLException;
    boolean actualizar(Equipo equipo) throws SQLException;
    boolean actualizarCamara(Camara camara) throws SQLException;
    boolean eliminar(int idEquipo) throws SQLException;
}