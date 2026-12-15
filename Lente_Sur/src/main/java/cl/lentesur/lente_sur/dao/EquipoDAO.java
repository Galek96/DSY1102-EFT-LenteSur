package cl.lentesur.lente_sur.dao;

import cl.lentesur.lente_sur.model.Camara;
import cl.lentesur.lente_sur.model.Equipo;

import java.sql.SQLException;
import java.util.List;

public interface EquipoDAO {
    boolean insertar(Equipo equipo) throws SQLException;
    List<Camara> listarCamaras() throws SQLException;
    boolean actualizarCamara(Camara camara) throws SQLException;
    boolean eliminar(int idEquipo) throws SQLException;
}