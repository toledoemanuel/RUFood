// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025

package rufood.persistence;
import java.io.IOException;
import java.util.List;
import rufood.exception.PersistenceException;
public interface Repository<T> {
    List<T> findAll();
    T findById(String id);
    void load() throws PersistenceException, IOException;
    void persist() throws PersistenceException;
    void remove(String id);
    void save(T entity);
}
