// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

import java.util.ArrayList;
import java.util.List;

import rufood.util.Validator;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;

public class Restaurant extends User {
    private String cnpj;
    private String foodType;
    private String openingHours;
    private boolean open;
    private int maxActiveOrders;
    private Address address;

    public Restaurant() {
    }

    public Restaurant(String name, String email, String password, String phone, String cnpj, String foodType, String openingHours, int maxActiveOrders, Address address)
            throws ValidationException {

        super(name, email, password, phone);
        setCnpj(cnpj);
        setFoodType(foodType);
        setOpeningHours(openingHours);
        setMaxActiveOrders(maxActiveOrders);
        setAddress(address);
        open = false;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) throws ValidationException {
        if (!Validator.isValidCnpj(cnpj))
            throw new ValidationException("CNPJ inválido.");
        this.cnpj = cnpj;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) throws ValidationException {
        Validator.validateRequired(foodType, "tipo de comida");
        this.foodType = foodType;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) throws ValidationException {
        Validator.validateRequired(openingHours, "horário de abertura");
        this.openingHours = openingHours;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public int getMaxActiveOrders() {
        return maxActiveOrders;
    }

    public void setMaxActiveOrders(int maxActiveOrders) throws ValidationException {
        Validator.validatePositive(maxActiveOrders, "limite de pedidos");
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) throws ValidationException {
        if (address == null)
            throw new ValidationException("Endereço inválido.");
        this.address = address;
    }

    @Override
    public UserType getType() {
        return UserType.RESTAURANT;
    }

    @Override
    public List<Order> getOrders(List<Order> orders) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getRestaurant() != null && order.getRestaurant().getId().equals(getId()))
                result.add(order);
        }
        return result;
    }

    @Override
    public List<Order> getOrdersAwaitingAction(List<Order> orders) {
        // definir com o grupo o que aguarda ação do cliente
        return new ArrayList<>();
    }
}
