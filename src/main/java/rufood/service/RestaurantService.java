// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.service;

import rufood.exception.ValidationException;
import rufood.persistence.OrderRepository;
import rufood.persistence.UserRepository;

public class RestaurantService {
    private UserRepository userRepository;
    private OrderRepository orderRepository;

    public RestaurantService(UserRepository userRepository, OrderRepository orderRepository) throws ValidationException {
        if(userRepository == null || orderRepository == null){
            throw new ValidationException("Os repositórios de usuário e pedido não podem ser nulos.");
        }
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }
}
