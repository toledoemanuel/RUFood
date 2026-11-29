// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025
package rufood.persistence;
import rufood.exception.PersistenceException;
import rufood.model.users.Identifiable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public abstract class FileRepository <T extends Identifiable> implements Repository<T>{
    protected Map<String, T> data = new HashMap<>();
    private final String filePath = getClass().getSimpleName();
    private static final String FILE_PATH = "rufood.data";
    private static final Map<String, Map<String, ?>> shared = new HashMap<>();
    public FileRepository(){shared.put(filePath, data);}
    @Override
    public List<T> findAll() {return new ArrayList<>(data.values());}
    @Override
    public T findById(String id){return data.get(id);}
    @Override
    public void save(T entity){data.put(entity.getId(), entity);}
    @Override
    public void remove(String id){data.remove(id);}
    @Override
    public void persist()throws PersistenceException{
        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream(new File(FILE_PATH)))) {
            writer.writeObject(shared);
        } catch (IOException e) {
            throw new PersistenceException("Erro no processo de escrita dos arquivos.", e);
        }
    }
    @Override
    public void load()throws PersistenceException{
        if(Files.notExists(Path.of(FILE_PATH))) return;

    }


}


