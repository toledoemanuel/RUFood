// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025
package rufood.persistence;
import rufood.exception.PersistenceException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileRepository <T>{
    private final String filePath;

    public FileRepository(String filePath) { // Cada repositório será um objeto, com tipo e arquivo;
        this.filePath = filePath;
    }
    private String read(){
        if(Files.notExists(Path.of(filePath))){return "";} // Se o arquivo não existir, o return encerra aqui mesmo
        StringBuilder content = new StringBuilder();
        try(BufferedReader reader = Files.newBufferedReader(Path.of(filePath))){
            String line;
            while((line = reader.readLine()) != null){
                content.append(line).append("\n");
            }
        } catch (IOException e){
            throw new PersistenceException("Não foi possível fazer a leitura dos dados", e);
        }
        return content.toString();
    }
}


