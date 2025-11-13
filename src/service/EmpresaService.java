package service;

import config.DatabaseConnection;
import dao.DomicilioFiscalDao;
import dao.EmpresaDao;
import entities.DomicilioFiscal;
import entities.Empresa;

import java.sql.Connection;
import java.util.List;

public class EmpresaService implements GenericService<Empresa> {

    private final EmpresaDao empresaDao = new EmpresaDao();
    private final DomicilioFiscalDao domicilioDao = new DomicilioFiscalDao();

    @Override
    public void insertar(Empresa entidad) throws Exception {
        validate(entidad);

        try (Connection conn = DatabaseConnection.getConnection()) {
            try {
                conn.setAutoCommit(false);

                // Crear domicilio primero (si existe)
                DomicilioFiscal d = entidad.getDomicilioFiscal();
                if (d != null) {
                    if (d.getId() == null) {
                        domicilioDao.crear(d, conn);
                    } else {
                        domicilioDao.actualizar(d, conn);
                    }
                    entidad.setDomicilioFiscal(d);
                }

                // Crear empresa
                empresaDao.crear(entidad, conn);
                conn.commit();

            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void actualizar(Empresa entidad) throws Exception {
        validate(entidad);

        try (Connection conn = DatabaseConnection.getConnection()) {
            try {
                conn.setAutoCommit(false);

                // Actualizar domicilio
                DomicilioFiscal d = entidad.getDomicilioFiscal();
                if (d != null) {
                    if (d.getId() == null) {
                        domicilioDao.crear(d, conn);
                        entidad.setDomicilioFiscal(d);
                    } else {
                        domicilioDao.actualizar(d, conn);
                    }
                }

                // Actualizar empresa
                empresaDao.actualizar(entidad, conn);

                conn.commit();

            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void eliminar(long id) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Leer la empresa
                Empresa empresa = empresaDao.leer(id);
                if (empresa != null && empresa.getDomicilioFiscal() != null) {
                    long idDom = empresa.getDomicilioFiscal().getId();
                    domicilioDao.eliminar(idDom, conn);
                }

                empresaDao.eliminar(id, conn);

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
    public Empresa getById(long id) throws Exception {
        return empresaDao.leer(id);
    }

    @Override
    public List<Empresa> getAll() throws Exception {
        return empresaDao.leerTodos();
    }

    // Método adicional: buscar por CUIT
    public Empresa buscarPorCuit(String cuit) throws Exception {
        return empresaDao.buscarPorCuit(cuit);
    }

    // --- VALIDACIONES ---
    private void validate(Empresa e) {
        if (e == null) throw new IllegalArgumentException("La empresa no puede ser null");
        if (e.getRazonSocial() == null || e.getRazonSocial().isBlank())
            throw new IllegalArgumentException("La razón social es obligatoria");
        if (e.getCuit() == null || e.getCuit().isBlank())
            throw new IllegalArgumentException("El CUIT es obligatorio");
        if (e.getCuit().length() > 13)
            throw new IllegalArgumentException("El CUIT no puede superar 13 caracteres");
    }
}
