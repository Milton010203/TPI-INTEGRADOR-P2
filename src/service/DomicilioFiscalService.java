package service;

import dao.DomicilioFiscalDao;
import entities.DomicilioFiscal;

import java.sql.Connection;
import java.util.List;

public class DomicilioFiscalService implements GenericService<DomicilioFiscal> {

    private final DomicilioFiscalDao dao = new DomicilioFiscalDao();

    @Override
    public void insertar(DomicilioFiscal entidad) throws Exception {
        validate(entidad);
        dao.crear(entidad);
    }

    @Override
    public void actualizar(DomicilioFiscal entidad) throws Exception {
        validate(entidad);
        try (Connection conn = config.DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                dao.actualizar(entidad, conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void eliminar(long id) throws Exception {
        try (Connection conn = config.DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                dao.eliminar(id, conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public DomicilioFiscal getById(long id) throws Exception {
        return dao.leer(id);
    }

    @Override
    public List<DomicilioFiscal> getAll() throws Exception {
        return dao.leerTodos();
    }

    private void validate(DomicilioFiscal d) {
        if (d == null) throw new IllegalArgumentException("Domicilio no puede ser null");
        if (d.getCalle() == null || d.getCalle().isBlank()) throw new IllegalArgumentException("Calle obligatoria");
        if (d.getCiudad() == null || d.getCiudad().isBlank()) throw new IllegalArgumentException("Ciudad obligatoria");
        if (d.getProvincia() == null || d.getProvincia().isBlank()) throw new IllegalArgumentException("Provincia obligatoria");
        if (d.getPais() == null || d.getPais().isBlank()) throw new IllegalArgumentException("Pais obligatorio");
    }
}
