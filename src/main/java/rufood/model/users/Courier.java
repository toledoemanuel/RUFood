// Autor: Enzo Neves Barata, Emanuel Nunes Gonçalves Toledo e Gabriel Moljo Domingues
// Matrícula: 202535023, 202535022 e 202576024

package rufood.model.users;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import rufood.util.Validator;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;

public class Courier extends User implements Rateable {
    private static final long serialVersionUID = 1L;

    private String cpf;
    private boolean available;
    private BigDecimal minDeliveryFee;
    private int maxVolume;
    private List<Rating> ratings = new ArrayList<>();

    public Courier() {
    }

    public Courier(String name, String email, String password, String phone, String cpf, BigDecimal minDeliveryFee, int maxVolume) throws ValidationException {
        super(name, email, password, phone);
        setCpf(cpf);
        setAvailable(true);
        setMinDeliveryFee(minDeliveryFee);
        setMaxVolume(maxVolume);
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws ValidationException {
        if (!Validator.isValidCpf(cpf))
            throw new ValidationException("CPF inválido.");

        this.cpf = cpf;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public BigDecimal getMinDeliveryFee() {
        return minDeliveryFee;
    }

    public void setMinDeliveryFee(BigDecimal minDeliveryFee) throws ValidationException {
        Validator.validatePositive(minDeliveryFee, "taxa mínima de entrega");
        this.minDeliveryFee = minDeliveryFee;
    }

    public int getMaxVolume() {
        return maxVolume;
    }

    public void setMaxVolume(int maxVolume) throws ValidationException {
        Validator.validatePositive(maxVolume, "volume máximo de entrega");
        this.maxVolume = maxVolume;
    }

    @Override
    public UserType getType() {
        return UserType.COURIER;
    }

    @Override
    public List<Order> getOrders(List<Order> orders) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            // getCourier() é null até o pedido ter um motoboy atribuído
            if (order.getCourier() != null && order.getCourier().getId().equals(getId()))
                result.add(order);
        }
        return result;
    }

    @Override
    public List<Order> getOrdersAwaitingAction(List<Order> orders) {
        // pedidos assumidos por este motoboy que ainda não foram encerrados
        List<Order> result = new ArrayList<>();
        for (Order order : getOrders(orders)) {
            if (order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.REJECTED)
                result.add(order);
        }
        return result;
    }

    @Override
    public void addRating(Rating rating) {
        if (rating == null) {
            return;
        }
        ratings.add(rating);
    }

    @Override
    public double getAverageRating() {
        if (ratings.isEmpty()) {
            return 0.0;
        }
        double soma = 0.0;
        for (Rating n : ratings) {
            soma += n.getStars();
        }
        return soma / ratings.size();
    }

    public boolean accepts(Order order) {
        if (order == null || !available || minDeliveryFee == null || order.getDeliveryFee() == null) {
            return false;
        }
        // BigDecimal não aceita ">=": compareTo >= 0 verifica se o frete é maior ou igual ao mínimo
        return order.getDeliveryFee().compareTo(minDeliveryFee) >= 0
                && order.getVolume() <= maxVolume;
    }

    public List<Order> getStatement(List<Order> orders) {
        List<Order> statement = new ArrayList<>();
        if (orders == null) {
            return statement;
        }
        for (Order order : getOrders(orders)) {
            if (order.getStatus() == OrderStatus.DELIVERED) {
                statement.add(order);
            }
        }
        // o2 antes de o1 ordena da entrega mais recente para a mais antiga
        statement.sort((o1, o2) -> {
            if (o1.getDeliveredAt() == null || o2.getDeliveredAt() == null) {
                return 0;
            }
            return o2.getDeliveredAt().compareTo(o1.getDeliveredAt());
        });
        return statement;
    }

    public BigDecimal calculateDailyEarnings(List<Order> orders, LocalDate date) {
        BigDecimal total = BigDecimal.ZERO;
        if (orders == null || date == null) {
            return total;
        }
        for (Order order : getStatement(orders)) {
            if (order.getDeliveredAt() != null && order.getDeliveredAt().toLocalDate().equals(date)) {
                // BigDecimal é imutável: o resultado de .add() precisa ser reatribuído
                total = total.add(order.getDeliveryFee()).add(order.getTip());
            }
        }
        return total;
    }
}