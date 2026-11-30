// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.model.orders;

import rufood.exception.InvalidDeliveryCodeException;
import rufood.model.menus.MenuItem;
import rufood.model.users.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class Order implements Identifiable {
    private String id;
    private String deliveryCode;
    private LocalDateTime createdAt;
    private OrderStatus status = OrderStatus.AWAITING_ACCEPTANCE;

    private Customer customer;
    private Address deliveryAddress;
    private Restaurant restaurant;
    private Courier courier;
    private Coupon coupon;
    private Rating rating;

    private List<OrderItem> items;

    // --- GETTERS ---
    public String getDeliveryCode() {
        return deliveryCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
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

    public Rating getRating() {
        return rating;
    }

    // retorna uma cópia por motivos de encapsulamento
    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public int getVolume() {
        int volume = 0;
        for (OrderItem item : items) {
            volume += item.getQuantity();
        }
        return volume;
    }

    public int getDistance() {
        return restaurant.getAddress().distanceTo(deliveryAddress);
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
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
    public void addItem(MenuItem item, int quantity) {

    }

    public void removeItem(MenuItem item) {

    }

    public void assignCourier(Courier courier) {
        // pessoa 5
    }

    public void applyCoupon(Coupon coupon) {

    }

    // --- CONTROLE DE STATUS ---
    private void changeStatus(OrderStatus newStatus) {
        if (!status.canTransitionTo(newStatus))
            throw new RuntimeException("Não se pode regredir ou pular o status de um pedido.");
        status = newStatus;
    }

    public void accept() {
        changeStatus(OrderStatus.PREPARING);
    }

    public void reject() {
        changeStatus(OrderStatus.REJECTED);
        // TODO: devolver valor ao cliente
    }

    public void finishDelivery(String code) throws InvalidDeliveryCodeException {
        if (!code.equals(deliveryCode)) throw new InvalidDeliveryCodeException("Código de entrega não coincide.");
        changeStatus(OrderStatus.DELIVERED);
    }

    public void dispatch() {
        if (courier != null) changeStatus(OrderStatus.OUT_FOR_DELIVERY);
    }

    @Override
    public String getId() {
        return id;
    }
}
