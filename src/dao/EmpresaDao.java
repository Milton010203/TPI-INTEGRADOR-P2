package dao;

import dao.GenericDao;
import config.DatabaseConnection;
import config.DatabaseConnection;
import entities.DomicilioFiscal;
import entities.Empresa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpresaDao implements GenericDao<Empresa> {

    private final DomicilioFiscalDao domicilioDao = new DomicilioFiscalDao();

    @Override
    public void crear(Empresa e, Connection conn) throws Exception {
        String sql = "INSERT INTO empresa (eliminado, razon_social, cuit, actividad_principal, email, domicilio_fiscal_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setBoolean(1, e.getEliminado() != null ? e.getEliminado() : false);
            ps.setString(2, e.getRazonSocial());
            ps.setString(3, e.getCuit());
            ps.setString(4, e.getActividadPrincipal());
            ps.setString(5, e.getEmail());
            if (e.getDomicilioFiscal() != null && e.getDomicilioFiscal().getId() != null) {
                ps.setLong(6, e.getDomicilioFiscal().getId());
            } else {
                ps.setNull(6, Types.BIGINT);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) e.setId(rs.getLong(1));
            }
        }
    }

    public void crear(Empresa e) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            crear(e, conn);
        }
    }

    @Override
    public Empresa leer(long id) throws Exception {
        String sql = "SELECT e.id as e_id, e.eliminado as e_elim, e.razon_social, e.cuit, e.actividad_principal, e.email, e.domicilio_fiscal_id, " +
                "d.id as d_id, d.eliminado as d_elim, d.calle, d.numero, d.ciudad, d.provincia, d.codigo_postal, d.pais " +
                "FROM empresa e LEFT JOIN domicilio_fiscal d ON e.domicilio_fiscal_id = d.id " +
                "WHERE e.id = ? AND e.eliminado = FALSE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<Empresa> leerTodos() throws Exception {
        String sql = "SELECT e.id as e_id, e.eliminado as e_elim, e.razon_social, e.cuit, e.actividad_principal, e.email, e.domicilio_fiscal_id, " +
                "d.id as d_id, d.eliminado as d_elim, d.calle, d.numero, d.ciudad, d.provincia, d.codigo_postal, d.pais " +
                "FROM empresa e LEFT JOIN domicilio_fiscal d ON e.domicilio_fiscal_id = d.id WHERE e.eliminado = FALSE";
        List<Empresa> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public void actualizar(Empresa e, Connection conn) throws Exception {
        String sql = "UPDATE empresa SET razon_social = ?, cuit = ?, actividad_principal = ?, email = ?, domicilio_fiscal_id = ?, eliminado = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getRazonSocial());
            ps.setString(2, e.getCuit());
            ps.setString(3, e.getActividadPrincipal());
            ps.setString(4, e.getEmail());
            if (e.getDomicilioFiscal() != null && e.getDomicilioFiscal().getId() != null) {
                ps.setLong(5, e.getDomicilioFiscal().getId());
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            ps.setBoolean(6, e.getEliminado() != null ? e.getEliminado() : false);
            ps.setLong(7, e.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(long id, Connection conn) throws Exception {
        String sql = "UPDATE empresa SET eliminado = TRUE WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public Empresa buscarPorCuit(String cuit) throws Exception {
        String sql = "SELECT id FROM empresa WHERE cuit = ? AND eliminado = FALSE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cuit);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long id = rs.getLong("id");
                    return leer(id);
                }
                return null;
            }
        }
    }

    public boolean existeEmpresaConDomicilio(Long domicilioId, Connection conn) throws Exception {
        if (domicilioId == null) return false;
        String sql = "SELECT COUNT(*) as cnt FROM empresa WHERE domicilio_fiscal_id = ? AND eliminado = FALSE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, domicilioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt") > 0;
                }
                return false;
            }
        }
    }

    private Empresa mapRow(ResultSet rs) throws SQLException {
        Empresa e = new Empresa();
        e.setId(rs.getLong("e_id"));
        e.setEliminado(rs.getBoolean("e_elim"));
        e.setRazonSocial(rs.getString("razon_social"));
        e.setCuit(rs.getString("cuit"));
        e.setActividadPrincipal(rs.getString("actividad_principal"));
        e.setEmail(rs.getString("email"));
        Long dId = rs.getLong("domicilio_fiscal_id");
        
        if (!rs.wasNull() && dId != 0) {
            DomicilioFiscal d = new DomicilioFiscal();
            d.setId(rs.getLong("d_id"));
            d.setEliminado(rs.getBoolean("d_elim"));
            d.setCalle(rs.getString("calle"));
            int num = rs.getInt("numero");
            if (!rs.wasNull()) d.setNumero(num);
            d.setCiudad(rs.getString("ciudad"));
            d.setProvincia(rs.getString("provincia"));
            d.setCodigoPostal(rs.getString("codigo_postal"));
            d.setPais(rs.getString("pais"));
            e.setDomicilioFiscal(d);
        }
        return e;
    }
}
