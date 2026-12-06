// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import rufood.exception.InsufficientBalanceException;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.util.Validator;

public class Customer extends User {
    private static final long serialVersionUID = 1L;

    private String cpf;
    private BigDecimal balance = BigDecimal.ZERO;
    private List<Address> addresses = new ArrayList<>();

    public Customer() {
    }

    public Customer(String name, String email, String password, String phone, String cpf, Address address) throws ValidationException {
        super(name, email, password, phone);
        setCpf(cpf);
        addAddress(address);
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws ValidationException {
        if (!Validator.isValidCpf(cpf))
            throw new ValidationException("CPF inválido.");
        this.cpf = cpf;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public List<Address> getAddresses() {
        return new ArrayList<>(addresses);
    }

    public void addAddress(Address address) throws ValidationException {
        // valido se é nulo ou incompleto com a verificação própria de Address
        Address.validateRequired(address);
        addresses.add(address);
    }

    public void removeAddress(Address address) {
        // Exceção não verificada
        if (addresses.size() <= 1)
            throw new IllegalStateException("O cliente deve ter pelo menos um endereço.");
        addresses.remove(address);
    }

    public void addCredit(BigDecimal amount) throws ValidationException {
        Validator.validatePositive(amount, "valor da recarga");
        balance = balance.add(amount);
    }

    public void debit(BigDecimal amount) throws InsufficientBalanceException, ValidationException {
        Validator.validatePositive(amount, "valor do débito");

        if (amount.compareTo(balance) > 0)
            throw new InsufficientBalanceException("Saldo insuficiente.");

        balance = balance.subtract(amount);
    }

    public void refund(BigDecimal amount) throws ValidationException {
        Validator.validatePositive(amount, "valor do estorno");
        balance = balance.add(amount);
    }

    @Override
    public UserType getType() {
        return UserType.CUSTOMER;
    }

    @Override
    public List<Order> getOrders(List<Order> orders) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getCustomer() != null && order.getCustomer().getId().equals(getId()))
                result.add(order);
        }
        return result;
    }

    @Override
    public List<Order> getOrdersAwaitingAction(List<Order> orders) {
        List<Order> result = new ArrayList<>();
        for (Order order : getOrders(orders)) {
            if (order.getStatus() == OrderStatus.DELIVERED
                    && (order.getRestaurantRating() == null || order.getCourierRating() == null))
                result.add(order);
        }
        return result;
    }
}
