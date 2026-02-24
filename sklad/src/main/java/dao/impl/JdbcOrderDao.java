package dao.impl;

import dao.OrderDao;
import model.Order;
import model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcOrderDao implements OrderDao {
    private static final Logger log = LoggerFactory.getLogger(JdbcOrderDao.class);

    @Override
    public Order create(Connection con, Order order) {
        String sql = "INSERT INTO orders(part_id, qty, customer_name, status) VALUES(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, order.getPartId());
            ps.setInt(2, order.getQty());
            ps.setString(3, order.getCustomerName());
            ps.setString(4, order.getStatus().name());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) order.setId(rs.getLong(1));
            }


            findById(con, order.getId()).ifPresent(o -> order.setCreatedAt(o.getCreatedAt()));

            return order;
        } catch (SQLException e) {
            log.error("DB error creating order: {}", order, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Order> findById(Connection con, long id) {
        String sql = "SELECT id, part_id, qty, customer_name, status, created_at FROM orders WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            log.error("DB error findById orderId={}", id, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Order> findAll(Connection con) {
        String sql = "SELECT id, part_id, qty, customer_name, status, created_at FROM orders ORDER BY id DESC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Order> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            log.error("DB error findAll orders", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Order> findByStatus(Connection con, OrderStatus status) {
        String sql = "SELECT id, part_id, qty, customer_name, status, created_at FROM orders WHERE status=? ORDER BY id DESC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        } catch (SQLException e) {
            log.error("DB error findByStatus={}", status, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean updateStatus(Connection con, long orderId, OrderStatus status) {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, orderId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("DB error updateStatus orderId={} status={}", orderId, status, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(Connection con, long id) {
        String sql = "DELETE FROM orders WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("DB error deleting order id={}", id, e);
            throw new RuntimeException(e);
        }
    }

    private Order map(ResultSet rs) throws SQLException {
        return new Order(
                rs.getLong("id"),
                rs.getLong("part_id"),
                rs.getInt("qty"),
                rs.getString("customer_name"),
                OrderStatus.valueOf(rs.getString("status")),
                rs.getString("created_at")
        );
    }
}
