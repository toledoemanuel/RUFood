// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.service;

import java.util.Objects;

import rufood.persistence.UserRepository;
import rufood.exception.AuthenticationException;
import rufood.exception.PersistenceException;
import rufood.exception.ValidationException;
import rufood.model.users.User;


public class AuthService 
{
    private final UserRepository userRepository;
    private User currentUser;
    private String currentAccountEmail;

    public AuthService(UserRepository userRepository)
    {
        this.userRepository = Objects.requireNonNull(userRepository, "O repositório de usuários é obrigatório.");
    }

    public User login (String email, String password) throws AuthenticationException 
    {
        if (email == null || email.isBlank() || password == null || password.isBlank())
            throw new AuthenticationException("E-mail ou senha inválidos.");
        
        User found = userRepository.findByEmail(email.trim());
        
        // authenticate verifica se o email e a senha batem (estão corretos em relação um ao outro)
        if (found == null || !found.authenticate(email.trim(), password))
            throw new AuthenticationException("E-mail ou senha inválidos.");

        currentUser = found;
        currentAccountEmail = found.getEmail();
        return currentUser;
    }

    public void logout()
    {
        currentUser = null;
        currentAccountEmail = null;
    }

    public User getCurrentUser() { return currentUser; }

    public void register(User user) throws AuthenticationException, PersistenceException 
    {
        requireAccountIdentity(user);
        if (userRepository.findById(user.getId()) != null)
            throw new AuthenticationException("Esta conta já está cadastrada.");

        // verifica se o email está de fato disponível (não está sendo utilizado)
        ensureEmailAvailable(user.getEmail(), null);
        
        userRepository.save(user); 
        userRepository.persist();
    }

    public void updateAccount(User user) throws AuthenticationException, PersistenceException 
    {
        requireOwnAccount(user);

        User storedUser = userRepository.findById(user.getId());
        if (storedUser == null)
            throw new AuthenticationException("Conta não encontrada.");
        

        ensureEmailAvailable(user.getEmail(), user.getId());

        userRepository.save(user);
        userRepository.persist();

        currentUser = user;
        currentAccountEmail = user.getEmail();
    }

    public void deleteAccount(User user) throws AuthenticationException, PersistenceException 
    {
        requireOwnAccount(user);
        
        if (userRepository.findById(user.getId()) == null)
            throw new AuthenticationException("Conta não encontrada.");

        userRepository.remove(user.getId());
        userRepository.persist();

        logout();
    }

    private void requireOwnAccount(User user) throws AuthenticationException 
    {
        // garante que o usuário só altera ou remove a própria conta
        if (!isCurrentUser(user))
            throw new AuthenticationException("Você só pode alterar a sua própria conta.");
    }

    private boolean isCurrentUser(User user)
    {
        return currentUser != null && currentUser.getId() != null
                && user != null && currentUser.getId().equals(user.getId());
    }

    private void requireAccountIdentity(User user) throws AuthenticationException
    {
        if (user == null || user.getId() == null || user.getId().isBlank())
            throw new AuthenticationException("Conta inválida.");
    }

    private void ensureEmailAvailable(String email, String ownerId) throws AuthenticationException 
    {
        for (User other : userRepository.findAll())
        {
            // Significa que eu cheguei no próprio usuário (em casos de alteração, por exemplo)
            if (ownerId != null && ownerId.equals(other.getId()))
                continue;

            if (other.getEmail() != null && other.getEmail().equalsIgnoreCase(email))
                throw new AuthenticationException("Já existe uma conta cadastrada com esse email.");
        }
    }
}
