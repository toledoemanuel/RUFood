// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

import java.util.ArrayList;
import java.util.List;

import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.util.Validator;

public class Customer extends User {
    private String cpf;
    private double balance;
    private List<Address> addresses = new ArrayList<>();

    public Customer() {
    }

    public Customer(String name, String email, String password, String phone, String cpf, Address address) throws ValidationException {
        super(name, email, password, phone);
        setCpf(cpf);    
        this.addresses.add(address);
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws ValidationException 
    {
        if (!Validator.isValidCpf(cpf))
            throw new ValidationException("CPF inválido.");
        this.cpf = cpf;
    }

    public double getBalance() {
        return balance;
    }

    public List<Address> getAddresses() {
        return new ArrayList<>(addresses);
    }

    public void addAddress(Address address) throws ValidationException
    {
        addresses.add(address);
    }

    public void removeAddress(Address address) {
        // Exceção não verificada
        if (addresses.size() <= 1)
            throw new IllegalStateException("O cliente deve ter pelo menos um endereço.");
        addresses.remove(address);
    }

    @Override
    public UserType getType() {
        return UserType.CUSTOMER;
    }

    @Override
    public List<Order> getOrders(List<Order> orders) {
        // filtrar pelos pedidos deste cliente quando Order tiver getCustomer()
        return new ArrayList<>();
    }

    @Override
    public List<Order> getOrdersAwaitingAction(List<Order> orders) {
        // definir com o grupo o que aguarda ação do cliente
        return new ArrayList<>();
    }
}