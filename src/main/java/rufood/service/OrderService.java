// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.service;

import rufood.exception.*;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.users.Restaurant;
import rufood.persistence.OrderRepository;

public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void acceptOrder(Restaurant restaurant, Order order)
            throws ValidationException, AuthenticationException, InvalidStatusTransitionException {
        requireRestaurantOwnsOrder(restaurant, order);
        order.accept();
        orderRepository.save(order);
    }

    public void rejectOrder(Restaurant restaurant, Order order)
            throws ValidationException, AuthenticationException, InvalidStatusTransitionException {
        requireRestaurantOwnsOrder(restaurant, order);
        order.reject();
        order.getCustomer().refund(order.calculateTotal());
        orderRepository.save(order);
    }

    public void placeOrder(Restaurant restaurant, Order order)
            throws RestaurantUnavailableException, InvalidStatusTransitionException, ValidationException, AuthenticationException, InsufficientBalanceException {
        requireRestaurantOwnsOrder(restaurant, order);
        if (!restaurant.isOpen())
            throw new RestaurantUnavailableException("O restaurante " + restaurant.getName() + " está fechado.");
        if (order.getStatus() != OrderStatus.DRAFT)
            throw new InvalidStatusTransitionException("O pedido já foi enviado ao restaurante.");

        order.getCustomer().debit(order.calculateTotal());
        order.sendToRestaurant();

        orderRepository.save(order);
    }

    public void dispatchOrder(Restaurant restaurant, Order order)
            throws ValidationException, AuthenticationException, InvalidStatusTransitionException {
        requireRestaurantOwnsOrder(restaurant, order);
        order.dispatch();
        orderRepository.save(order);
    }

    // conferir se o restaurante só mexe nos pedidos feitos para ele
    private void requireRestaurantOwnsOrder(Restaurant restaurant, Order order)
            throws ValidationException, AuthenticationException {
        if (restaurant == null)
            throw new ValidationException("Restaurante inválido.");
        if (order == null)
            throw new ValidationException("Pedido inválido.");

        if (!order.getRestaurant().getId().equals(restaurant.getId()))
            throw new AuthenticationException("Este pedido não pertence a este restaurante.");
    }
}
