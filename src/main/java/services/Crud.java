package services;

import java.util.List;

public interface Crud<T> {


    void create(T obj) throws Exception;

    void update(T obj) throws Exception;

    boolean delete(T obj) throws Exception;

    List<T> getAll() throws Exception;


    /*void ajouter(T t);
    void modifier(T t);
    boolean supprimer(int id);
    T recupererParId(int id);
    List<T> recupererTout();*/

}
