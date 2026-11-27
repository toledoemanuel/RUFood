package rufood.service;

import java.util.*;

import rufood.persistence.Repository;
import rufood.exception.AuthenticationException;
import rufood.model.users.User;


public class AuthService 
{
    private final Repository<User> userRepository;
    private User currentUser;

    public AuthService(Repository<User> userRepository)
    {
        this.userRepository = userRepository;
    }

    public User login (String email, String password) 
    {
        if (email == null)
                throw new AuthenticationException("E-mail ou senha inválidos.");
        
        User found = findByEmail(email.trim());
        
        // authenticate verifica se o email e a senha batem (estão corretos em relação um ao outro)
        if (found == null || !found.authenticate(email.trim(), password))
            throw new AuthenticationException("E-mail ou senha inválidos");

        currentUser = found;
        return currentUser;
    }

    private User findByEmail(String email)
    {
        // Admitindo que o findAll() que ainda será implementado retorna todos os elementos da lista de Users
        List<User> users = userRepository.findAll();

        for (User user : users)
        {
            String userEmail = user.getEmail();

            // evita lançar um NullPointerException caso userEmail seja igual a null, o que aconteceria no próximo if
            if (userEmail == null)
                continue;

            if (userEmail.equalsIgnoreCase(email))
                    return user;
        }

        return null;
    }
}
