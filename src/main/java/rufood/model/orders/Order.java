// Autor: Enzo Neves Barata e Gabriel Moljo Domingues
// Matrícula: 202535023 e 202576024

package rufood.model.orders;

import rufood.exception.InvalidCouponException;
import rufood.exception.InvalidDeliveryCodeException;
import rufood.exception.InvalidStatusTransitionException;
import rufood.exception.RestaurantUnavailableException;
import rufood.exception.ValidationException;
import rufood.model.menus.MenuItem;
import rufood.model.users.*;
import rufood.util.Validator;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class Order implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String deliveryCode;
    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;
    private OrderStatus status = OrderStatus.DRAFT;

    private Customer customer;
    private Address deliveryAddress;
    private Restaurant restaurant;
    private Courier courier;
    private Coupon coupon;
    private Rating restaurantRating;
    private Rating courierRating;
    private BigDecimal tip = BigDecimal.ZERO;

    // <item do cardápio, quantidade e preço no momento>
    // LinkedHashMap mantém a ordem
    // usei map porque não faz sentido ter dois orderitem dentro de uma lista e aí manualmente eu estava olhando se já tinha na lista.
    // A lista estava virando um map, basicamente.
    private Map<MenuItem, OrderItem> items;

    public Order(Customer customer, Restaurant restaurant, Address deliveryAddress, OrderItem item) throws ValidationException {
        if (customer == null)
            throw new ValidationException("O pedido deve ter um cliente.");
        if (restaurant == null)
            throw new ValidationException("O pedido deve ter um restaurante.");
        if (deliveryAddress == null)
            throw new ValidationException("O pedido deve ter um endereço de entrega.");
        if (item == null)
            throw new ValidationException("O pedido deve ter pelo menos um item.");

        id = UUID.randomUUID().toString();
        deliveryCode = generateDeliveryCode();
        createdAt = LocalDateTime.now();

        this.customer = customer;
        this.restaurant = restaurant;
        this.deliveryAddress = deliveryAddress;
        items = new LinkedHashMap<>();
        putItem(item.getMenuItem(), item.getQuantity());
    }

    public Order(Customer customer, Restaurant restaurant, Address deliveryAddress, MenuItem item, int itemQuantity) throws ValidationException {
        this(customer, restaurant, deliveryAddress, new OrderItem(item, itemQuantity));
    }

    private static String generateDeliveryCode() {
        Random r = new Random();
        return String.format("%04d", r.nextInt(10000));
    }

    // --- GETTERS ---
    public String getDeliveryCode() {
        return deliveryCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public Courier getCourier() {
        return courier;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public Rating getRestaurantRating() {
        return restaurantRating;
    }

    public Rating getCourierRating() {
        return courierRating;
    }

    public BigDecimal getTip() {
        // se carregar algum arquivo antigo sem esse campo salvo, evita retornar null e quebrar soma
        return tip != null ? tip : BigDecimal.ZERO;
    }

    // retorna uma cópia por motivos de encapsulamento e também pra ser uma lista porque outras partes do projeot precisam que retorne list
    public List<OrderItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public int getVolume() {
        int volume = 0;
        for (OrderItem item : items.values()) {
            volume += item.getQuantity();
        }
        return volume;
    }

    public int getDistance() {
        return restaurant.getAddress().distanceTo(deliveryAddress);
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items.values()) {
            subtotal = subtotal.add(item.getSubtotal());
        }
        return subtotal;
    }

    public BigDecimal getDeliveryFee() {
        return DeliveryFeeCalculator.calculate(getDistance());
    }

    public BigDecimal getDiscount() {
        if (coupon == null) return BigDecimal.ZERO;
        return coupon.calculateDiscount(getSubtotal());
    }

    public BigDecimal calculateTotal() {
        return getSubtotal().add(getDeliveryFee()).subtract(getDiscount());
    }

    // --- GERENCIAR ---
    public void addItem(MenuItem item, int quantity) throws ValidationException, InvalidStatusTransitionException {
        requireDraft("Não é possível alterar os itens de um pedido já enviado.");
        putItem(item, quantity);
    }

    private void putItem(MenuItem item, int quantity) throws ValidationException {
        if (item == null)
            throw new ValidationException("Item inválido.");
        if (!item.isAvailable())
            throw new ValidationException("O item " + item.getName() + " não está disponível.");

        // se o item já está no pedido, soma a quantidade em vez de criar outra linha
        OrderItem existing = items.get(item);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            return;
        }

        items.put(item, new OrderItem(item, quantity));
    }

    public void removeItem(MenuItem item) throws ValidationException, InvalidStatusTransitionException {
        requireDraft("Não é possível alterar os itens de um pedido já enviado.");

        if (!items.containsKey(item))
            throw new ValidationException("O item não está no pedido.");
        if (items.size() <= 1)
            throw new ValidationException("O pedido deve ter pelo menos um item.");

        items.remove(item);
    }

    public void assignCourier(Courier courier) throws ValidationException, InvalidStatusTransitionException {
        if (courier == null)
            throw new ValidationException("Motoboy inválido.");
        // o motoboy so pega o pedido enquanto ta em preparo; quem muda pra OUT_FOR_DELIVERY dps eh o restaurante no dispatch
        if (status != OrderStatus.PREPARING)
            throw new InvalidStatusTransitionException("O pedido só pode receber um motoboy enquanto estiver em preparo.");
        // evita q dois motoboys assumam a mesma entrega
        if (this.courier != null)
            throw new ValidationException("Este pedido já possui um motoboy atribuído.");

        this.courier = courier;
    }

    public void setRestaurantRating(Rating rating) throws ValidationException, InvalidStatusTransitionException {
        validateRating(rating);
        if (this.restaurantRating != null)
            throw new ValidationException("O restaurante já foi avaliado neste pedido.");

        this.restaurantRating = rating;
    }

    public void setCourierRating(Rating rating) throws ValidationException, InvalidStatusTransitionException {
        validateRating(rating);
        if (courier == null)
            throw new ValidationException("Este pedido não possui motoboy para avaliar.");
        if (this.courierRating != null)
            throw new ValidationException("O motoboy já foi avaliado neste pedido.");

        this.courierRating = rating;
    }

    private void validateRating(Rating rating) throws ValidationException, InvalidStatusTransitionException {
        if (rating == null)
            throw new ValidationException("Avaliação inválida.");
        if (status != OrderStatus.DELIVERED)
            throw new InvalidStatusTransitionException("Só é possível avaliar um pedido já entregue.");
        if (!rating.getAuthor().getId().equals(customer.getId()))
            throw new ValidationException("Apenas o cliente que fez o pedido pode avaliá-lo.");
    }

    public void addTip(BigDecimal amount) throws ValidationException, InvalidStatusTransitionException {
        // checa null e valor positivo antes de somar a gorjeta
        if (amount == null)
            throw new ValidationException("Valor da gorjeta inválido.");
        Validator.validatePositive(amount, "gorjeta");
        if (status != OrderStatus.DELIVERED)
            throw new InvalidStatusTransitionException("Só é possível dar gorjeta após a entrega do pedido.");

        // usa getTip() pra garantir q nao ta nulo e reatribui pq BigDecimal eh imutavel
        this.tip = getTip().add(amount);
    }

    public void applyCoupon(Coupon coupon) throws InvalidCouponException, InvalidStatusTransitionException {
        requireDraft("Não é possível alterar o cupom de um pedido já enviado.");
        if (coupon == null)
            throw new InvalidCouponException("Cupom inválido.");
        if (!coupon.isActive())
            throw new InvalidCouponException("Este cupom está inativo.");
        if (!coupon.isValid(LocalDate.now()))
            throw new InvalidCouponException("Este cupom está vencido ou não tem data de validade.");
        if (!coupon.isApplicable(getSubtotal())) {
            throw new InvalidCouponException("Subtotal mínimo de R$" + coupon.getMinOrderValue() + " não atingido para esse cupom.");
        }
        this.coupon = coupon;
    }

    public void removeCoupon() throws InvalidStatusTransitionException {
        requireDraft("Não é possível alterar o cupom de um pedido já enviado.");

        coupon = null;
    }

    private void requireDraft(String message) throws InvalidStatusTransitionException {
        if (status != OrderStatus.DRAFT)
            throw new InvalidStatusTransitionException(message);
    }

    // --- CONTROLE DE STATUS ---
    private void changeStatus(OrderStatus newStatus) throws InvalidStatusTransitionException {
        if (!status.canTransitionTo(newStatus))
            throw new InvalidStatusTransitionException("Não se pode regredir ou pular o status de um pedido.");
        status = newStatus;
    }

    public void sendToRestaurant() throws InvalidStatusTransitionException, RestaurantUnavailableException {
        if (status != OrderStatus.DRAFT)
            throw new InvalidStatusTransitionException("O pedido já foi enviado ao restaurante.");
        if (!restaurant.isOpen())
            throw new RestaurantUnavailableException("O restaurante " + restaurant.getName() + " está fechado.");

        changeStatus(OrderStatus.AWAITING_ACCEPTANCE);
    }

    public void accept() throws InvalidStatusTransitionException {
        changeStatus(OrderStatus.PREPARING);
    }

    public void reject() throws InvalidStatusTransitionException {
        changeStatus(OrderStatus.REJECTED);
    }

    public void finishDelivery(String code) throws InvalidDeliveryCodeException, InvalidStatusTransitionException {
        if (!deliveryCode.equals(code)) throw new InvalidDeliveryCodeException("Código de entrega não coincide.");
        changeStatus(OrderStatus.DELIVERED);
        // salva a hora da entrega so depois de validar codigo e status, pra usar no calculo de ganhos do dia
        this.deliveredAt = LocalDateTime.now();
    }

    public void dispatch() throws InvalidStatusTransitionException {
        if (courier == null)
            throw new InvalidStatusTransitionException("O pedido não pode sair para entrega sem um motoboy.");
        changeStatus(OrderStatus.OUT_FOR_DELIVERY);
    }

    @Override
    public String getId() {
        return id;
    }
}
