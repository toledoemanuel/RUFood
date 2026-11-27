// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.service;

import rufood.persistence.UserRepository;
import rufood.exception.AuthenticationException;
import rufood.model.users.User;


public class AuthService 
{
    private final UserRepository userRepository;
    private User currentUser;

    public AuthService(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    public User login (String email, String password) 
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

    public void register(User user)
    {
        // Verifica se o email está vazio
        requireEmail(user.getEmail());
        user.setEmail(user.getEmail().trim());
        ensureEmailAvailable(user.getEmail(), null);
        // user.validate() quando estiver feito
        // userRepository.save(user) quando estiver pronto
    }
    
    private void requireEmail(String email)
    {
        if (email == null || email.isBlank())
            throw new AuthenticationException("O e-mail é obrigatório.");
    }

    private void ensureEmailAvailable(String email, String ownerId)
    {
        User existing = userRepository.findByEmail(email);

        if (existing != null && !existing.getId().equals(ownerId))
            throw new AuthenticationException("Já existe uma conta cadastrada com esse email.");
    }

}
