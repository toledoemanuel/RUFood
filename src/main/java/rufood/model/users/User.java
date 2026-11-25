// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

import java.util.UUID;

public abstract class User implements Identifiable
{
    private String id;
    private String name;
    private String email;
    private String phone;
    private String password;

    protected User() { }

    protected  User(String name, String email, String password, String phone)
    {
        // Gera um id aleatório para cada objeto
        this.id = UUID.randomUUID().toString();

        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }

    public String getId() { return id; }
    
    public String getName() { return name; }
    
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    
    public void setPhone(String phone) { this.phone = phone; }

    public void changePassword(String newHash) { this.password = newHash; }
}
