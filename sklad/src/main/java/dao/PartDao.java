package dao;

import model.Part;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface PartDao {
    Part create(Connection con, Part part);
    Optional<Part> findById(Connection con, long id);
    List<Part> findAll(Connection con);
    List<Part> findByNameLike(Connection con, String nameLike);
    boolean update(Connection con, Part part);
    boolean delete(Connection con, long id);

    boolean decreaseStock(Connection con, long partId, int qty);
}