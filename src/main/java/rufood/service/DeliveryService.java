// Autor: Gabriel Moljo Domingues
// Matrícula: 202576024

package rufood.service;

import java.util.ArrayList;
import java.util.List;

import rufood.exception.InvalidStatusTransitionException;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.users.Courier;
import rufood.persistence.OrderRepository;
import rufood.persistence.UserRepository;

public class DeliveryService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public DeliveryService(OrderRepository orderRepository, UserRepository userRepository) {
        if (orderRepository == null || userRepository == null) {
            throw new IllegalArgumentException("Os repositórios não podem ser nulos.");
        }
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public List<Order> getAvailableOrders(Courier courier) throws ValidationException {
        if (courier == null) {
            throw new ValidationException("Motoboy inválido.");
        }
        List<Order> availableOrders = new ArrayList<>();
        for (Order order : orderRepository.findAwaitingCourier()) {
            if (courier.accepts(order)) {
                availableOrders.add(order);
            }
        }
        return availableOrders;
    }

    public void acceptDelivery(Courier courier, Order order) throws ValidationException, InvalidStatusTransitionException {
        if (courier == null || order == null) {
            throw new ValidationException("Motoboy e pedido são obrigatórios.");
        }
        if (!courier.accepts(order)) {
            throw new ValidationException("O pedido não atende às condições de frete, volume ou disponibilidade do motoboy.");
        }
        order.assignCourier(courier);
        orderRepository.save(order);
    }
}