package dao;

import dao.GenericDao;
import config.DatabaseConnection;
import config.DatabaseConnection;
import entities.DomicilioFiscal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DomicilioFiscalDao implements GenericDao<DomicilioFiscal> {

    @Override
    public void crear(DomicilioFiscal d, Connection conn) throws Exception {
        String sql = "INSERT INTO domicilio_fiscal (eliminado, calle, numero, ciudad, provincia, codigo_postal, pais) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setBoolean(1, d.getEliminado() != null ? d.getEliminado() : false);
            ps.setString(2, d.getCalle());
            if (d.getNumero() != null) ps.setInt(3, d.getNumero()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, d.getCiudad());
            ps.setString(5, d.getProvincia());
            ps.setString(6, d.getCodigoPostal());
            ps.setString(7, d.getPais());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) d.setId(rs.getLong(1));
            }
        }
    }

    public void crear(DomicilioFiscal d) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            crear(d, conn);
        }
    }

    @Override
    public DomicilioFiscal leer(long id) throws Exception {
        String sql = "SELECT id, eliminado, calle, numero, ciudad, provincia, codigo_postal, pais FROM domicilio_fiscal WHERE id = ? AND eliminado = FALSE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DomicilioFiscal d = mapRow(rs);
                    return d;
                }
                return null;
            }
        }
    }

    @Override
    public List<DomicilioFiscal> leerTodos() throws Exception {
        String sql = "SELECT id, eliminado, calle, numero, ciudad, provincia, codigo_postal, pais FROM domicilio_fiscal WHERE eliminado = FALSE";
        List<DomicilioFiscal> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public void actualizar(DomicilioFiscal d, Connection conn) throws Exception {
        String sql = "UPDATE domicilio_fiscal SET calle = ?, numero = ?, ciudad = ?, provincia = ?, codigo_postal = ?, pais = ?, eliminado = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getCalle());
            if (d.getNumero() != null) ps.setInt(2, d.getNumero()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, d.getCiudad());
            ps.setString(4, d.getProvincia());
            ps.setString(5, d.getCodigoPostal());
            ps.setString(6, d.getPais());
            ps.setBoolean(7, d.getEliminado() != null ? d.getEliminado() : false);
            ps.setLong(8, d.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(long id, Connection conn) throws Exception {
        String sql = "UPDATE domicilio_fiscal SET eliminado = TRUE WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private DomicilioFiscal mapRow(ResultSet rs) throws SQLException {
        DomicilioFiscal d = new DomicilioFiscal();
        d.setId(rs.getLong("id"));
        d.setEliminado(rs.getBoolean("eliminado"));
        d.setCalle(rs.getString("calle"));
        int num = rs.getInt("numero");
        if (!rs.wasNull()) d.setNumero(num);
        d.setCiudad(rs.getString("ciudad"));
        d.setProvincia(rs.getString("provincia"));
        d.setCodigoPostal(rs.getString("codigo_postal"));
        d.setPais(rs.getString("pais"));
        return d;
    }
}
