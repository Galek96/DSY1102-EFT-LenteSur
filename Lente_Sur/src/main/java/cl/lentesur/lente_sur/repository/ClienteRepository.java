package cl.lentesur.lente_sur.repository;

import cl.lentesur.lente_sur.dao.ClienteDAO;
import cl.lentesur.lente_sur.model.Cliente;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;
    private final List<Cliente> cacheClientes = new ArrayList<>();

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> listar() throws SQLException {
        cacheClientes.clear();
        cacheClientes.addAll(clienteDAO.listarTodos());
        return new ArrayList<>(cacheClientes);
    }

    public boolean agregar(Cliente cliente) throws SQLException {
        boolean insertado = clienteDAO.insertar(cliente);
        if (insertado) {
            cacheClientes.add(cliente);
        }
        return insertado;
    }

    public boolean actualizar(Cliente cliente) throws SQLException {
        boolean actualizado = clienteDAO.actualizar(cliente);
        if (actualizado) {
            listar();
        }
        return actualizado;
    }

    public boolean eliminar(int idCliente) throws SQLException {
        boolean eliminado = clienteDAO.eliminar(idCliente);
        if (eliminado) {
            cacheClientes.removeIf(c -> c.getIdCliente() == idCliente);
        }
        return eliminado;
    }

    public Cliente buscar(int idCliente) {
        for (Cliente c : cacheClientes) {
            if (c.getIdCliente() == idCliente) {
                return c;
            }
        }
        return null;
    }

    public List<Cliente> buscar(String filtro) {
        String texto = filtro == null ? "" : filtro.trim().toLowerCase();
        List<Cliente> encontrados = new ArrayList<>();
        for (Cliente c : cacheClientes) {
            if (c.getNombre().toLowerCase().contains(texto)
                    || c.getRut().toLowerCase().contains(texto)
                    || c.getCorreo().toLowerCase().contains(texto)) {
                encontrados.add(c);
            }
        }
        return encontrados;
    }
}