package dao;

import model.Order;
import model.OrderStatus;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface OrderDao {
    Order create(Connection con, Order order);
    Optional<Order> findById(Connection con, long id);
    List<Order> findAll(Connection con);
    List<Order> findByStatus(Connection con, OrderStatus status);
    boolean updateStatus(Connection con, long orderId, OrderStatus status);
    boolean delete(Connection con, long id);
}