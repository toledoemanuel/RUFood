package rufood.persistence;

import java.util.List;

import rufood.model.users.User;

public class UserRepository 
{

    public User findByEmail(String email)
    {
        // Admitindo que o findAll() que ainda será implementado retorna todos os elementos da lista de Users
        List<User> users = findAll();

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
