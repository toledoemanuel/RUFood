// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.model.menus;

import rufood.exception.ValidationException;
import rufood.model.users.Identifiable;
import rufood.util.Validator;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class MenuItem implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private boolean available;
    private boolean dailySpecial;

    public MenuItem(String name, String description, BigDecimal price, boolean available, boolean dailySpecial) throws ValidationException {
        this.id = UUID.randomUUID().toString(); // gera um id aleatório e o converte pra String
        setName(name);
        setDescription(description);
        setPrice(price);
        setAvailable(available);
        setDailySpecial(dailySpecial);
    }

    @Override
    public String getId() {
        return this.id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws ValidationException {
        if(name == null || name.isBlank()){
            throw new ValidationException("O nome do item é obrigatório.");
        }
        if(name.trim().length() <= 1){
            throw new ValidationException("O nome do item deve conter mais de um caractere.");
        }
        this.name = name;

    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) throws ValidationException {
        Validator.validatePositive(price, "preço do item");
        this.price = price;
    }

    public boolean isDailySpecial() {
        return dailySpecial;
    }

    public void setDailySpecial(boolean dailySpecial) {
        this.dailySpecial = dailySpecial;
    }


    //Compara itens pelo ID em vez da memória (ex: permite que items.remove(item) ache e exclua um prato carregado de arquivo).
    @Override
    public boolean equals(Object o){ // regra para comparar se dois objetos são iguais
        if(this == o) return true; // true se os objetos apontam pro mesmo endereço de memória
        if(o == null || getClass() != o.getClass()) return false; // false se o outro objeto for nulo ou de outra classe
        MenuItem menuItem = (MenuItem) o; // converte a referencia generica (objects) pra menuItem
        return Objects.equals(id, menuItem.id); // considera os dois iguais somente se tiverem o mesmo ID
    }

    // Gera um índice numérico pelo ID para coleções hash (ex: evita pratos duplicados no HashSet ou soma quantidades no HashMap).
    @Override
    public int hashCode() { // vai gerar um código de busca pra coleções
        return Objects.hash(id); // calculo esse codigo usando o mesmo id do equals
    }
}
