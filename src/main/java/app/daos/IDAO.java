package app.daos;

import java.util.List;

public interface IDAO<T, I> {

    T find(I i);
    List<T> findAll();
    T create(T t);
    T update(I i, T t);
    void delete(I i);
    boolean validatePrimaryKey(I i);

}
