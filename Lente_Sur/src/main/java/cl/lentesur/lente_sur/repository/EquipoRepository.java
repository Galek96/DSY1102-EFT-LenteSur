package cl.lentesur.lente_sur.repository;

import cl.lentesur.lente_sur.dao.EquipoDAO;
import cl.lentesur.lente_sur.model.Camara;
import cl.lentesur.lente_sur.model.Equipo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipoRepository {

    private final EquipoDAO equipoDAO;
    private final List<Camara> cacheCamaras = new ArrayList<>();

    public EquipoRepository(EquipoDAO equipoDAO) {
        this.equipoDAO = equipoDAO;
    }

    public List<Camara> listarCamaras() throws SQLException {
        cacheCamaras.clear();
        cacheCamaras.addAll(equipoDAO.listarCamaras());
        return new ArrayList<>(cacheCamaras);
    }

    public boolean agregar(Equipo equipo) throws SQLException {
        boolean insertado = equipoDAO.insertar(equipo);
        if (insertado && equipo instanceof Camara camara) {
            cacheCamaras.add(camara);
        }
        return insertado;
    }

    public boolean actualizarCamara(Camara camara) throws SQLException {
        boolean actualizado = equipoDAO.actualizarCamara(camara);
        if (actualizado) {
            listarCamaras();
        }
        return actualizado;
    }

    public boolean eliminar(int idEquipo) throws SQLException {
        boolean eliminado = equipoDAO.eliminar(idEquipo);
        if (eliminado) {
            cacheCamaras.removeIf(c -> c.getIdEquipo() == idEquipo);
        }
        return eliminado;
    }

    public Camara buscar(int idEquipo) {
        for (Camara c : cacheCamaras) {
            if (c.getIdEquipo() == idEquipo) {
                return c;
            }
        }
        return null;
    }

    public List<Camara> buscar(String filtro) {
        String texto = filtro == null ? "" : filtro.trim().toLowerCase();
        List<Camara> encontradas = new ArrayList<>();
        for (Camara c : cacheCamaras) {
            if (c.getCodigo().toLowerCase().contains(texto)
                    || c.getMarca().toLowerCase().contains(texto)
                    || c.getModelo().toLowerCase().contains(texto)
                    || c.getTipoCamara().toLowerCase().contains(texto)) {
                encontradas.add(c);
            }
        }
        return encontradas;
    }
}