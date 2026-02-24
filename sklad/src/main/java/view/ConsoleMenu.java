package view;

import config.DbManager;
import dao.OrderDao;
import dao.PartDao;
import model.OrderStatus;
import model.Part;
import service.Service;

import java.sql.Connection;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final DbManager db;
    private final PartDao partDao;
    private final OrderDao orderDao;
    private final Service service;

    public ConsoleMenu(DbManager db, PartDao partDao, OrderDao orderDao, Service service) {
        this.db = db;
        this.partDao = partDao;
        this.orderDao = orderDao;
        this.service = service;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("""
         Склад / Заказы
        1. Список запчастей
        2. Добавить запчасть
        3. Поиск запчастей по названию 
        4. Обновить запчасть 
        5. Удалить запчасть 
        6. Оформить заказ 
        7. Список заказов
        8. Фильтр заказов по статусу
        9. Изменить статус заказа
        0. Выход
        """);

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> listParts();
                case "2" -> addPart(sc);
                case "3" -> searchParts(sc);
                case "4" -> updatePart(sc);
                case "5" -> deletePart(sc);
                case "6" -> placeOrder(sc);
                case "7" -> listOrders();
                case "8" -> filterOrders(sc);
                case "9" -> updateOrderStatus(sc);
                case "0" -> { return; }
                default -> System.out.println("Неизвестная команда.");
            }
        }
    }

    private void listParts() {
        try (Connection con = db.getConnection()) {
            List<Part> parts = partDao.findAll(con);
            if (parts.isEmpty()) System.out.println("(пусто)");
            else parts.forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("Ошибка при чтении запчастей ");
        }
    }

    private void addPart(Scanner sc) {
        try (Connection con = db.getConnection()) {
            Part p = new Part();
            System.out.print("Название: ");
            p.setName(sc.nextLine().trim());
            System.out.print("SKU: ");
            p.setSku(blankToNull(sc.nextLine()));
            System.out.print("Количество: ");
            p.setQuantity(Integer.parseInt(sc.nextLine().trim()));
            System.out.print("Цена: ");
            p.setPriceCents(Integer.parseInt(sc.nextLine().trim()));

            partDao.create(con, p);
            System.out.println("Добавлено: " + p);
        } catch (Exception e) {
            System.out.println("Ошибка добавления");
        }
    }

    private void searchParts(Scanner sc) {
        try (Connection con = db.getConnection()) {
            System.out.print("Строка поиска: ");
            String q = sc.nextLine().trim();
            var found = partDao.findByNameLike(con, q);
            if (found.isEmpty()) System.out.println("(ничего не найдено)");
            else found.forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("Ошибка поиска");
        }
    }

    private void updatePart(Scanner sc) {
        try (Connection con = db.getConnection()) {
            System.out.print("ID запчасти: ");
            long id = Long.parseLong(sc.nextLine().trim());

            var opt = partDao.findById(con, id);
            if (opt.isEmpty()) {
                System.out.println("Запчасть не найдена.");
                return;
            }

            Part p = opt.get();
            System.out.println("Текущее: " + p);

            System.out.print("Новое название : ");
            String name = sc.nextLine();
            if (!name.isBlank()) p.setName(name.trim());

            System.out.print("Новый SKU : ");
            String sku = sc.nextLine();
            if (!sku.isBlank()) {
                if (sku.trim().equals("-")) p.setSku(null);
                else p.setSku(sku.trim());
            }

            System.out.print("Новое количество : ");
            String qStr = sc.nextLine();
            if (!qStr.isBlank()) p.setQuantity(Integer.parseInt(qStr.trim()));

            System.out.print("Новая цена : ");
            String priceStr = sc.nextLine();
            if (!priceStr.isBlank()) p.setPriceCents(Integer.parseInt(priceStr.trim()));

            boolean ok = partDao.update(con, p);
            System.out.println(ok ? "Обновлено: " + p : "Не удалось обновить");
        } catch (Exception e) {
            System.out.println("Ошибка обновления");
        }
    }

    private void deletePart(Scanner sc) {
        try (Connection con = db.getConnection()) {
            System.out.print("ID запчасти: ");
            long id = Long.parseLong(sc.nextLine().trim());
            boolean ok = partDao.delete(con, id);
            System.out.println(ok ? "Удалено." : "Не найдено / не удалено.");
        } catch (Exception e) {
            System.out.println("Ошибка удаления");
        }
    }

    private void placeOrder(Scanner sc) {
        try {
            System.out.print("ID запчасти: ");
            long partId = Long.parseLong(sc.nextLine().trim());
            System.out.print("Количество: ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Имя клиента: ");
            String customer = sc.nextLine().trim();

            var created = service.placeOrder(partId, qty, customer);
            System.out.println("Заказ оформлен: " + created);
        } catch (Exception e) {
            System.out.println("Не удалось оформить заказ: " + e.getMessage());
        }
    }

    private void listOrders() {
        try (Connection con = db.getConnection()) {
            var orders = orderDao.findAll(con);
            if (orders.isEmpty()) System.out.println("(пусто)");
            else orders.forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("Ошибка чтения заказов");
        }
    }

    private void filterOrders(Scanner sc) {
        try (Connection con = db.getConnection()) {
            System.out.print("Статус (NEW/IN_PROGRESS/DONE/CANCELED): ");
            OrderStatus st = OrderStatus.valueOf(sc.nextLine().trim().toUpperCase());
            var orders = orderDao.findByStatus(con, st);
            if (orders.isEmpty()) System.out.println("(пусто)");
            else orders.forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("Ошибка фильтра");
        }
    }

    private void updateOrderStatus(Scanner sc) {
        try (Connection con = db.getConnection()) {
            System.out.print("ID заказа: ");
            long orderId = Long.parseLong(sc.nextLine().trim());
            System.out.print("Новый статус (NEW/IN_PROGRESS/DONE/CANCELED): ");
            OrderStatus st = OrderStatus.valueOf(sc.nextLine().trim().toUpperCase());

            boolean ok = orderDao.updateStatus(con, orderId, st);
            System.out.println(ok ? "Статус обновлен." : "Заказ не найден.");
        } catch (Exception e) {
            System.out.println("Ошибка обновления статуса ");
        }
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}