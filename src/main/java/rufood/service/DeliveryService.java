// Autor: Gabriel Moljo Domingues
// Matrícula: 202576024

package rufood.service;

import rufood.model.orders.OrderStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import rufood.exception.InsufficientBalanceException;
import rufood.exception.InvalidDeliveryCodeException;
import rufood.exception.InvalidStatusTransitionException;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.users.Courier;
import rufood.model.users.Customer;
import rufood.model.users.Rating;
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

    public void finishDelivery(Courier courier, Order order, String deliveryCode)
            throws ValidationException, InvalidDeliveryCodeException, InvalidStatusTransitionException {
        if (courier == null || order == null) {
            throw new ValidationException("Motoboy e pedido são obrigatórios.");
        }
        // impede que outro motoboy encerre um pedido que não assumiu
        if (order.getCourier() == null || !order.getCourier().getId().equals(courier.getId())) {
            throw new ValidationException("Este pedido pertence a outro motoboy.");
        }
        order.finishDelivery(deliveryCode);
        orderRepository.save(order);
    }

    public void rateCourier(Customer customer, Order order, int stars, String comment)
            throws ValidationException, InvalidStatusTransitionException {
        if (customer == null || order == null) {
            throw new ValidationException("Cliente e pedido são obrigatórios.");
        }
        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new ValidationException("Apenas o cliente que fez o pedido pode avaliá-lo.");
        }
        if (order.getCourier() == null) {
            throw new ValidationException("Este pedido não possui motoboy para avaliar.");
        }
        Rating rating = new Rating(customer, stars, comment);
        order.setCourierRating(rating);
        order.getCourier().addRating(rating);

        // persiste nos dois repositórios porque pedido e lista de avaliações do motoboy mudaram
        orderRepository.save(order);
        userRepository.save(order.getCourier());
    }

    public void giveTip(Customer customer, Order order, BigDecimal amount)
            throws ValidationException, InvalidStatusTransitionException, InsufficientBalanceException {
        if (customer == null || order == null) {
            throw new ValidationException("Cliente e pedido são obrigatórios.");
        }
        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new ValidationException("Apenas o cliente que fez o pedido pode dar gorjeta.");
        }
        if (order.getCourier() == null) {
            throw new ValidationException("Este pedido não possui motoboy atribuído.");
        }
        // valida o status antes de debitar para não descontar saldo caso o pedido não esteja entregue
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new InvalidStatusTransitionException("Só é possível dar gorjeta após a entrega do pedido.");
        }

        customer.debit(amount);
        order.addTip(amount);

        orderRepository.save(order);
        userRepository.save(customer);
    }
}