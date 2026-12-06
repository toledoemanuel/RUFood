// Autor: Emanuel Nunes Gonçalves Toledo
// Co-autor: Lucas de Castro Rocha
// Matrícula: 202535022 e 202576026

package rufood.model.users;
import java.util.ArrayList;
import java.util.List;

import rufood.model.menus.Menu;
import rufood.model.orders.Coupon;
import rufood.util.Validator;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;

public class Restaurant extends User implements Rateable 
{
    private static final long serialVersionUID = 1L;

    private String cnpj;
    private FoodType foodType;
    private String openingHours;
    private boolean open;
    private int maxActiveOrders;
    private Address address;
    private Menu menu;
    private List<Coupon> coupons;
    private final List<Rating> ratings = new ArrayList<>();


    // construtor padrão: necessário para desserialização (persistência) e testes,
    // inicializa o cardápio e a lista de cupons vazios
    public Restaurant() {
        this.menu = new Menu();
        this.coupons = new ArrayList<>();
    }

    public Restaurant(String name, String email, String password, String phone, String cnpj, FoodType foodType, String openingHours, int maxActiveOrders, Address address)
            throws ValidationException {

        super(name, email, password, phone);
        setCnpj(cnpj);
        setFoodType(foodType);
        setOpeningHours(openingHours);
        setMaxActiveOrders(maxActiveOrders);
        setAddress(address);
        open = false;
        this.menu = new Menu();
        this.coupons = new ArrayList<>();

    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) throws ValidationException {
        if (!Validator.isValidCnpj(cnpj))
            throw new ValidationException("CNPJ inválido.");
        this.cnpj = cnpj;
    }

    public FoodType getFoodType() {
        return foodType;
    }

    public void setFoodType(FoodType foodType) throws ValidationException
    {
        if (foodType == null)
            throw new ValidationException("O campo tipo de comida é obrigatório.");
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
        this.maxActiveOrders = maxActiveOrders;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) throws ValidationException {
        // valido se é nulo ou incompleto com a verificação própria de Address
        Address.validateRequired(address);
        this.address = address;
    }

    public Menu getMenu(){
        return menu;
    }

    public void setMenu(Menu menu) throws ValidationException{
        if(menu == null){
            throw new ValidationException("Cardápio inválido.");
        }
        this.menu = menu;
    }

    public List<Coupon> getCoupons(){
        return coupons;
    }

    public void addCoupon(Coupon coupon) throws ValidationException{
        if(coupon == null){
            throw new ValidationException("O cupom não pode ser nulo.");
        }
        if(this.coupons.contains(coupon)){ // usa o equals dos cupons pra impedir codigos repetidos
            throw new ValidationException("Já existe um cupom cadastrado com esse código.");
        }
        this.coupons.add(coupon);
    }

    public void removeCoupon(Coupon coupon){
        this.coupons.remove(coupon);
    }

    public Coupon findCoupon(String code){
        if(code == null || code.isBlank()){
            return null;
        }
        String normalizedCode = code.trim().toUpperCase();
        for(Coupon coupon : this.coupons){
            if(coupon.getCode().equals(normalizedCode)){
                return coupon;
            }
        }
        return null;
    }

    @Override
    public void addRating(Rating rating) {
        if (rating == null)
            return;

        ratings.add(rating);
    }

    @Override
    public double getAverageRating() {
        if (ratings.isEmpty())
            return 0.0;

        double sum = 0.0;
        for (Rating rating : ratings)
            sum += rating.getStars();

        return sum / ratings.size();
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
        // pedidos em AWAITING_ACCEPTANCE (deve aceitar ou recusar) e em PREPARING com motoboy já definido
        List<Order> result = new ArrayList<>();
        for (Order order : getOrders(orders)) {
            boolean toAccept = order.getStatus() == OrderStatus.AWAITING_ACCEPTANCE;
            boolean toDispatch = order.getStatus() == OrderStatus.PREPARING && order.getCourier() != null;
            if (toAccept || toDispatch)
                result.add(order);
        }
        return result;
    }
}
