// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.service;

import rufood.persistence.UserRepository;
import rufood.exception.AuthenticationException;
import rufood.exception.PersistenceException;
import rufood.model.users.User;


public class AuthService 
{
    private final UserRepository userRepository;
    private User currentUser;

    public AuthService(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    public User login (String email, String password) throws AuthenticationException 
    {
        // preciso verificar, pois na linha abaixo eu uso o método email.trim(), caso o email seja null, dá problema
        if (email == null)
                throw new AuthenticationException("E-mail ou senha inválidos.");
        
        User found = userRepository.findByEmail(email.trim());
        
        // authenticate verifica se o email e a senha batem (estão corretos em relação um ao outro)
        if (found == null || !found.authenticate(email.trim(), password))
            throw new AuthenticationException("E-mail ou senha inválidos.");

        currentUser = found;
        return currentUser;
    }

    public void logout() { currentUser = null; }

    public User getCurrentUser() { return currentUser; }

    public void register(User user) throws AuthenticationException, PersistenceException 
    {
        // verifica se o email está de fato disponível (não está sendo utilizado)
        ensureEmailAvailable(user.getEmail(), null);
        
        userRepository.save(user); 
        userRepository.persist();
    }

    public void updateAccount(User user) throws AuthenticationException, PersistenceException 
    {
        requireOwnAccount(user);

        if (userRepository.findById(user.getId()) == null)
            throw new AuthenticationException("Conta não encontrada.");
        
        // verifica se o email está de fato disponível (não está sendo utilizado)
        ensureEmailAvailable(user.getEmail(), user.getId());

        userRepository.save(user);
        userRepository.persist();

        currentUser = user;
    }

    public void deleteAccount(User user) throws AuthenticationException, PersistenceException 
    {
        requireOwnAccount(user);
        
        if (userRepository.findById(user.getId()) == null)
            throw new AuthenticationException("Conta não encontrada.");

        userRepository.remove(user.getId());
        userRepository.persist();

        currentUser = null;
    }

    private void requireOwnAccount(User user) throws AuthenticationException 
    {
        // garante que o usuário só altera ou remove a própria conta
        if (!isCurrentUser(user))
            throw new AuthenticationException("Você só pode alterar a sua própria conta.");
    }

    private boolean isCurrentUser(User user)
    {
        return currentUser != null && currentUser.getId().equals(user.getId());
    }

    private void ensureEmailAvailable(String email, String ownerId) throws AuthenticationException 
    {
        for (User other : userRepository.findAll())
        {
            if (other.getId().equals(ownerId))
                continue;

            if (other.getEmail() != null && other.getEmail().equalsIgnoreCase(email))
                throw new AuthenticationException("Já existe uma conta cadastrada com esse email.");
        }
    }
}
