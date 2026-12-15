package cl.lentesur.lente_sur.dao;

import cl.lentesur.lente_sur.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    boolean insertar(Cliente cliente) throws SQLException;
    List<Cliente> listarTodos() throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
    boolean eliminar(int idCliente) throws SQLException;
}