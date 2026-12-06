// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.model.menus;

import rufood.exception.ValidationException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MenuSection implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private List<MenuItem> items;

    public MenuSection(String name) throws ValidationException {
        setName(name);
        items = new ArrayList<>();
    }

    public void setName(String name) throws ValidationException {
        if (name == null || name.isBlank()) {
            throw new ValidationException("O nome da seção é obrigatório.");
        }
        if (name.trim().length() <= 1) {
            throw new ValidationException("O nome da seção deve conter mais de um caractere.");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<MenuItem> getItems(){
        return this.items;
    }

    public void addItem(MenuItem item) throws ValidationException{
        if(item == null){
            throw new ValidationException("O item não pode ser nulo.");
        }
        if(this.items.contains(item)){
            throw new ValidationException("Este item já está cadastrado.");
        }
        this.items.add(item);
    }

    public void removeItem(MenuItem item){
        this.items.remove(item);
    }

    //Compara seções pelo nome normalizado (ex: impede seções duplicadas e permite removeSection no Menu)
    @Override
    public boolean equals(Object o){ // regra para comparar se dois objetos são iguais
        if(this == o) return true; // true se os objetos apontam pro mesmo endereço de memória
        if(o == null || getClass() != o.getClass()) return false; // false se o outro objeto for nulo ou de outra classe
        MenuSection that = (MenuSection) o;
        String currentName = (name != null) ? name.trim().toLowerCase() : null;
        String otherName = (that.name != null) ?that.name.trim().toLowerCase() : null;
        return Objects.equals(currentName, otherName);
    }

    //Gera um índice numérico pelo nome normalizado para manter o contrato com o equals
    @Override
    public int hashCode() { // vai gerar um código de busca pra coleções
        String normalizedName = (name != null) ? name.trim().toLowerCase() : null;
        return Objects.hash(normalizedName);
    }
}
