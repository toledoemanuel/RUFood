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
        // ignora null pra nao sujar a lista e quebrar na hora de calcular a media
        if (rating == null) {
            return;
        }
        ratings.add(rating);
    }

    @Override
    public double getAverageRating() {
        // se nao tiver nenhuma avaliacao retorna 0 direto pra nao dividir por zero (q daria NaN no double)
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
        // se o motoboy tiver indisponivel ou algum dado vier nulo ja barra aqui
        if (order == null || !available || minDeliveryFee == null || order.getDeliveryFee() == null) {
            return false;
        }
        // tem q usar compareTo pq BigDecimal nao aceita >=, >= 0 significa frete maior ou igual ao minimo
        // alem disso o total de itens do pedido tem q caber no volume maximo da bag
        return order.getDeliveryFee().compareTo(minDeliveryFee) >= 0
                && order.getVolume() <= maxVolume;
    }

    public List<Order> getStatement(List<Order> orders) {
        List<Order> statement = new ArrayList<>();
        if (orders == null) {
            return statement;
        }
        // reaproveita getOrders pra filtrar so os pedidos desse motoboy e pega so os ja entregues
        for (Order order : getOrders(orders)) {
            if (order.getStatus() == OrderStatus.DELIVERED) {
                statement.add(order);
            }
        }
        // compara o2 com o1 (ordem decrescente) pra deixar as entregas mais recentes no topo do extrato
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
        // usa o proprio extrato (q ja filtra motoboy e status DELIVERED) e checa so o dia da entrega
        for (Order order : getStatement(orders)) {
            // usa equals pq LocalDate eh objeto (== compararia referencia)
            if (order.getDeliveredAt() != null && order.getDeliveredAt().toLocalDate().equals(date)) {
                // precisa atribuir de volta pro total pq BigDecimal nao altera o proprio valor no .add()
                total = total.add(order.getDeliveryFee()).add(order.getTip());
            }
        }
        return total;
    }
}