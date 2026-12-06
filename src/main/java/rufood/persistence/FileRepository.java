// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025
package rufood.persistence;
import rufood.exception.PersistenceException;
import rufood.model.users.Identifiable;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public abstract class FileRepository <T extends Identifiable> implements Repository<T>
{
    protected Map<String, T> data = new HashMap<>();

    // registra o nome dependendo da classe (Courier, Customer, Restaurant)
    private final String key = getClass().getSimpleName();
    private static final String FILE_PATH = "rufood.data";
    
    // "?" é porque não guarda apenas um tipo específico de informação (wildcard, que funciona como uma espécie de generics)
    // é utilizado pois o shared armazena tanto os users quanto os orders
    private static final Map<String, Map<String, ?>> shared = new HashMap<>();

    public FileRepository()
    {
        shared.put(key, data);
    }

    @Override
    public List<T> findAll() 
    {
        // retorna apenas os valores de data (chave:valor) em formato de List
        return new ArrayList<>(data.values());
    }

    @Override
    public T findById(String id)
    {
        return data.get(id);
    }

    @Override
    public void save(T entity)
    {
        data.put(entity.getId(), entity);
    }

    @Override
    public void remove(String id)
    {
        data.remove(id);
    }

    @Override
    public void persist()throws PersistenceException
    {
        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream(new File(FILE_PATH)))) 
        {
            writer.writeObject(shared);
        } 
        catch (IOException e) 
        {
            throw new PersistenceException("Erro no processo de escrita dos arquivos.", e);
        }
    }

    @Override
    public void load() throws PersistenceException 
    {
        if(Files.notExists(Path.of(FILE_PATH))) 
            return;

        try(ObjectInputStream reader = new ObjectInputStream(new FileInputStream(FILE_PATH)))
        {
            Map<String, Map<String, ?>> loaded = (Map<String, Map<String, ?>>) reader.readObject();
            for (String name : shared.keySet()) 
            {
                if (loaded.containsKey(name)) 
                {
                    Map<String, Object> current = (Map<String, Object>) shared.get(name);
                    current.clear();
                    current.putAll(loaded.get(name));
                }
            }
        } 
        catch (IOException | ClassCastException | ClassNotFoundException e)
        {
            throw new PersistenceException("Erro no processo de carregamento dos arquivos.", e);
        }
    }
}


