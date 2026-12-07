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

// servico q junta as regras de entrega, avaliacao do motoboy e gorjeta entre Order, Courier e Customer
public class DeliveryService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    // recebe os repositorios prontos de fora (MainFrame) pra usar a mesma instancia na memoria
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
        // busca os pedidos em preparo sem motoboy e filtra so os q batem com frete minimo e volume dele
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
        // confere as preferencias de novo aqui pra garantir q nao aceite pedido fora do padrao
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
        // confere pelo id se eh o mesmo motoboy, impedindo outro de encerrar entrega q nao eh dele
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
        // seta no pedido primeiro: se ja tiver avaliado ou nao entregue, da erro antes de adicionar no motoboy
        order.setCourierRating(rating);
        order.getCourier().addRating(rating);

        // salva nos dois repositorios pq mudou tanto o pedido quanto a lista de notas do motoboy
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
        // checa se ja foi entregue antes de debitar, senao tirava dinheiro do cliente e dps falhava no addTip
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new InvalidStatusTransitionException("Só é possível dar gorjeta após a entrega do pedido.");
        }

        // debita antes de adicionar a gorjeta (se nao tiver saldo suficiente para aqui)
        customer.debit(amount);
        order.addTip(amount);

        // atualiza pedido (nova gorjeta) e cliente (saldo descontado)
        orderRepository.save(order);
        userRepository.save(customer);
    }
}