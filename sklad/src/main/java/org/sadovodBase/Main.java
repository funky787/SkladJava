package org.sadovodBase;

import config.DbConfig;
import config.DbManager;
import dao.OrderDao;
import dao.PartDao;
import dao.impl.JdbcOrderDao;
import dao.impl.JdbcPartDao;
import service.Service;
import view.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        DbConfig cfg = DbConfig.load();
        DbManager db = new DbManager(cfg);

        db.initSchema();

        PartDao partDao = new JdbcPartDao();
        OrderDao orderDao = new JdbcOrderDao();
        Service service = new Service(db, partDao, orderDao);

        new ConsoleMenu(db, partDao, orderDao, service).run();
    }
}