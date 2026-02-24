package dao.impl;

import dao.PartDao;
import model.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcPartDao implements PartDao {
    private static final Logger log = LoggerFactory.getLogger(JdbcPartDao.class);

    @Override
    public Part create(Connection con, Part part) {
        String sql = "INSERT INTO parts(name, sku, quantity, price_cents) VALUES(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, part.getName());
            if (part.getSku() == null || part.getSku().isBlank()) ps.setNull(2, Types.VARCHAR);
            else ps.setString(2, part.getSku());
            ps.setInt(3, part.getQuantity());
            ps.setInt(4, part.getPriceCents());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) part.setId(rs.getLong(1));
            }
            return part;
        } catch (SQLException e) {
            log.error("DB error creating part: {}", part, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Part> findById(Connection con, long id) {
        String sql = "SELECT id, name, sku, quantity, price_cents FROM parts WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            log.error("DB error findById partId={}", id, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Part> findAll(Connection con) {
        String sql = "SELECT id, name, sku, quantity, price_cents FROM parts ORDER BY id";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Part> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            log.error("DB error findAll parts", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Part> findByNameLike(Connection con, String nameLike) {
        String sql = "SELECT id, name, sku, quantity, price_cents FROM parts WHERE name LIKE ? ORDER BY name";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + nameLike + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Part> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        } catch (SQLException e) {
            log.error("DB error findByNameLike='{}'", nameLike, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean update(Connection con, Part part) {
        String sql = "UPDATE parts SET name=?, sku=?, quantity=?, price_cents=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, part.getName());
            if (part.getSku() == null || part.getSku().isBlank()) ps.setNull(2, Types.VARCHAR);
            else ps.setString(2, part.getSku());
            ps.setInt(3, part.getQuantity());
            ps.setInt(4, part.getPriceCents());
            ps.setLong(5, part.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("DB error updating part: {}", part, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(Connection con, long id) {
        String sql = "DELETE FROM parts WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("DB error deleting part id={}", id, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean decreaseStock(Connection con, long partId, int qty) {
        String sql = "UPDATE parts SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setLong(2, partId);
            ps.setInt(3, qty);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("DB error decreaseStock partId={} qty={}", partId, qty, e);
            throw new RuntimeException(e);
        }
    }

    private Part map(ResultSet rs) throws SQLException {
        return new Part(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("sku"),
                rs.getInt("quantity"),
                rs.getInt("price_cents")
        );
    }
}