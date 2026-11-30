// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.model.orders;

import rufood.exception.InvalidDeliveryCodeException;
import rufood.model.menus.MenuItem;
import rufood.model.users.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    private ArrayList<OrderItem> items;

    // --- GETTERS ---
    public OrderStatus getStatus() {
        return status;
    }

    public int getVolume() {
        int volume = 0;
        for (OrderItem item : items) {
            volume += item.getQuantity();
        }
        return volume;
    }

    public int getDistance() {

    }

    public BigDecimal calculateTotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            subtotal = subtotal.add(item.getSubtotal());
        }

        BigDecimal discount = coupon.calculateDiscount(subtotal);

        return subtotal + delivery - discount;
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
