// Autor: Emanuel Nunes Gonçalves Toledo
// Co-autor: Enzo Neves Barata
// Matrícula: 202535022 e 202535023

package rufood.model.users;

import java.util.UUID;

import org.apache.commons.validator.routines.EmailValidator;
import rufood.util.Validator;

import java.io.Serializable;
import java.util.List;

import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.util.PasswordHasher;

public abstract class User implements Identifiable, Serializable
{
    // Identifica a versão de User gravada pela serialização do Java.
    // Na leitura, o Java compara esse valor com o do arquivo e rejeita versões diferentes.
    // O valor explícito evita que mudanças compatíveis alterem o identificador automaticamente.
    private static final long serialVersionUID = 1L;

    private static final int MIN_PASSWORD_LENGTH = 6;

    private String id;
    private String name;
    private String email;
    private String phone;
    private String password;

    protected User() { }

    protected User(String name, String email, String password, String phone) throws ValidationException {
        validatePassword(password);

        // Gera um id aleatório para cada objeto
        this.id = UUID.randomUUID().toString();

        setName(name);
        setEmail(email);
        changePassword(password);
        setPhone(phone);
    }

    private void validatePassword(String password) throws ValidationException 
    {
        Validator.validateRequired(password, "Senha");
        if (password == null || password.length() < MIN_PASSWORD_LENGTH)
            throw new ValidationException("A senha deve ter no mínimo " + MIN_PASSWORD_LENGTH + " caracteres.");
    }

    public String getName() { return name; }
    
    public void setName(String name) throws ValidationException
    {
        Validator.validateName(name);
        this.name = name.trim(); 
    }
    
    public String getEmail() { return email; }
    
    public void setEmail(String email) throws ValidationException
    {
        Validator.validateRequired(email, "E-mail");
        // usando a biblioteca Apache Commons: https://stackoverflow.com/questions/624581/what-is-the-best-java-email-address-validation-method
        if (!EmailValidator.getInstance().isValid(email))
            throw new ValidationException("O e-mail deve ter um formato válido.");
        this.email = email.trim(); 
    }    

    public String getPhone() { return phone; }
    
    public void setPhone(String phone) throws ValidationException
    {
        Validator.validatePhone(phone);
        this.phone = phone.trim(); 
    }

    public void changePassword(String newPassword) throws ValidationException {
        validatePassword(newPassword);
        this.password = PasswordHasher.hash(newPassword); 
    }

    public boolean authenticate(String email, String password)
    {
        if (email == null || password == null || this.email == null || this.password == null)
            return false;

        // Usando o hash para comparar (questão de segurança)
        return this.email.equalsIgnoreCase(email) && this.password.equals(PasswordHasher.hash(password));
    }


    public abstract UserType getType();

    public abstract List<Order> getOrders(List<Order> orders);

    public abstract List<Order> getOrdersAwaitingAction(List<Order> orders);

    @Override 
    public String getId() { return id; }

}
