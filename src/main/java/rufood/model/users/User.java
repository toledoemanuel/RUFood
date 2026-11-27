// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

import java.util.UUID;
import java.util.List;

import rufood.exception.AuthenticationException;
import rufood.model.orders.Order;
import rufood.util.PasswordHasher;

public abstract class User implements Identifiable
{
    private String id;
    private String name;
    private String email;
    private String phone;
    private String password;

    private static final int MIN_PASSWORD_LENGTH = 6;

    protected User() { }

    protected User(String name, String email, String password, String phone)
    {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH)
            throw new AuthenticationException("A senha deve ter no mínimo " + MIN_PASSWORD_LENGTH + " caracteres.");

        // Gera um id aleatório para cada objeto
        this.id = UUID.randomUUID().toString();

        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }

    public String getName() { return name; }
    
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    
    public void setEmail(String email) { this.email = email.trim(); }
    
    public String getPhone() { return phone; }
    
    public void setPhone(String phone) { this.phone = phone; }

    public void changePassword(String newHash) { this.password = newHash; }

    public boolean authenticate(String email, String password)
    {
        if (email == null || password == null || this.email == null || this.password == null)
            return false;

        // Usando o hash para comparar (questão de segurança)
        return this.email.equalsIgnoreCase(email) && this.password.equals(PasswordHasher.hash(password));
    }

    // Implementar validate() quando Validator estiver implementado

    public abstract UserType getType();

    public abstract List<Order> getOrders(List<Order> orders);

    public abstract List<Order> getOrdersAwaitingAction(List<Order> orders);

    @Override 
    public String getId() { return id; }

}
