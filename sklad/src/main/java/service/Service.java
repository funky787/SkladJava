package service;

import config.DbManager;
import dao.OrderDao;
import dao.PartDao;
import model.Order;
import model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;

public class Service {
    private static final Logger log = LoggerFactory.getLogger(Service.class);

    private final DbManager db;
    private final PartDao partDao;
    private final OrderDao orderDao;

    public Service(DbManager db, PartDao partDao, OrderDao orderDao) {
        this.db = db;
        this.partDao = partDao;
        this.orderDao = orderDao;
    }

    public Order placeOrder(long partId, int qty, String customerName) {
        try (Connection con = db.getConnection()) {
            con.setAutoCommit(false);

            try {
                boolean ok = partDao.decreaseStock(con, partId, qty);
                if (!ok) {
                    con.rollback();
                    throw new IllegalStateException("Недостаточно запчастей на складе или запчасть не найдена");
                }

                Order o = new Order();
                o.setPartId(partId);
                o.setQty(qty);
                o.setCustomerName(customerName);
                o.setStatus(OrderStatus.NEW);

                Order created = orderDao.create(con, o);

                con.commit();
                return created;

            } catch (Exception ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (Exception e) {
            log.error("Failed to place order partId={} qty={} customer='{}'", partId, qty, customerName, e);
            throw new RuntimeException(e);
        }
    }
}