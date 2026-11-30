package rufood.persistence;
import java.util.ArrayList;
import java.util.List;

import rufood.model.users.Courier;
import rufood.model.users.Restaurant;
import rufood.model.users.User;
public class UserRepository extends FileRepository<User>
{
    public User findByEmail(String email)
    {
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
    public List<Restaurant> findRestaurants(){
        List<Restaurant> restaurants = new ArrayList<>();
        List<User> users = findAll();
        for(User user : users)
        {
            if(user instanceof Restaurant)
            {
                restaurants.add((Restaurant) user);
            }
        }
        return restaurants;
    }
}
