package services;

import java.util.List;

public interface Crud<T> {
    void create(T obj) throws Exception;

    boolean update(T obj) throws Exception;

    boolean delete(T obj) throws Exception;

    List<T> getAll() throws Exception;

}
