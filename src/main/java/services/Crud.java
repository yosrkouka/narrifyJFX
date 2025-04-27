package services;

import java.util.List;

public interface Crud<T> {
    void ajouter(T t);
    void modifier(T t);
    boolean supprimer(int id);
    T recupererParId(int id);
    List<T> recupererTout();
}
