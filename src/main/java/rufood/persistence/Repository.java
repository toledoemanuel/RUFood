// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025

package rufood.persistence;
import rufood.model.users.Identifiable;
import java.util.List;
import java.util.Optional;
// segue o contrato de Identifiable, precisa do Id;
public interface Repository<T extends Identifiable> {

    void save(T entity); //insere ou substitui

    Optional<T> findById(String id);

    List<T> findAll();

    boolean delete(String id); // True se remove o objeto com o ID, se não, false
}
