// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

import java.util.ArrayList;
import java.util.List;

import rufood.util.Validator;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;

public class Restaurant extends User
{
    private String cnpj;
    private String foodType;
    private String openingHours;
    private boolean open;
    private int maxActiveOrders;
    private Address address;

    public Restaurant() { }

    public Restaurant(String name, String email, String password, String phone, String cnpj, String foodType, String openingHours, int maxActiveOrders, Address address)
    {
        super(name, email, password, phone);
        this.cnpj = cnpj;
        this.foodType = foodType;
        this.openingHours = openingHours;
        this.maxActiveOrders = maxActiveOrders;
        this.address = address;
        open = false;
    }

    public String getCnpj() { return cnpj; }

    public void setCnpj(String cnpj) { this.cnpj = cnpj; }

    public String getFoodType() { return foodType; }

    public void setFoodType(String foodType) { this.foodType = foodType; }

    public String getOpeningHours() { return openingHours; }

    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    
    public boolean isOpen() { return open; }

    public void setOpen(boolean open) { this.open = open; }

    public int getMaxActiveOrders() { return maxActiveOrders; }

    public void setMaxActiveOrders(int maxActiveOrders) { this.maxActiveOrders = maxActiveOrders; }

    public Address getAddress() { return address; }

    public void setAddress(Address address) { this.address = address; }

    @Override 
    public void validate() throws ValidationException {
        super.validate();

        if (!Validator.isValidCnpj(cnpj))
            throw new ValidationException("CNPJ inválido.");

        if (address == null)
            throw new ValidationException("Endereço inválido.");
        address.validate();

        Validator.validateRequired(foodType, "tipo de comida");
        Validator.validateRequired(openingHours, "horário de abertura");
        Validator.validatePositive(maxActiveOrders, "limite de pedidos");
    }

    @Override
    public UserType getType() { return UserType.RESTAURANT; }

    @Override
    public List<Order> getOrders(List<Order> orders)
    {
        // filtrar pelos pedidos deste cliente quando Order tiver getRestaurant()
        return new ArrayList<>();
    }

    @Override
    public List<Order> getOrdersAwaitingAction(List<Order> orders)
    {
        // definir com o grupo o que aguarda ação do cliente
        return new ArrayList<>();
    }
}
