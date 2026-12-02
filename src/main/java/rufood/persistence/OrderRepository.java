// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025
package rufood.persistence;

import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.users.Courier;
import rufood.model.users.Customer;
import rufood.model.users.Restaurant;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class OrderRepository extends FileRepository<Order> {
    public List<Order> findByCustomer(Customer customer) {
        List<Order> orders = findAll();
        List<Order> ordersByCustomer = new ArrayList<>();
        for (Order order : orders) {
            if (order.getCustomer().getId().equals(customer.getId())) {
                ordersByCustomer.add(order);
            }
        }
        return ordersByCustomer;
    }

    public List<Order> findByRestaurant(Restaurant restaurant) {
        List<Order> ordersByRestaurant = new ArrayList<>();
        List<Order> orders = findAll();
        for (Order order : orders) {
            if (Objects.equals(order.getRestaurant().getId(), restaurant.getId())) {
                ordersByRestaurant.add(order);
            }
        }
        return ordersByRestaurant;
    }

    public List<Order> findByCourier(Courier courier) {
        List<Order> ordersByCourier = new ArrayList<>();
        List<Order> orders = findAll();
        for (Order order : orders) {
            if (order.getCourier() == null) {
                continue;
            }
            if (Objects.equals(order.getCourier().getId(), courier.getId())) {
                ordersByCourier.add(order);
            }
        }
        return ordersByCourier;
    }

    public List<Order> findAwaitingCourier() {
        List<Order> ordersAwaitingCourier = new ArrayList<>();
        List<Order> orders = findAll();
        for (Order order : orders) {
            if ((order.getStatus() == OrderStatus.PREPARING) && order.getCourier() == null) {
                ordersAwaitingCourier.add(order);
            }
        }
        return ordersAwaitingCourier;
    }

    public int countActiveOrders(Restaurant restaurant) {
        int activeOrders = 0;
        List<Order> orders = findByRestaurant(restaurant);
        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.AWAITING_ACCEPTANCE ||
                    order.getStatus() == OrderStatus.PREPARING ||
                    order.getStatus() == OrderStatus.OUT_FOR_DELIVERY) {
                activeOrders++;
            }
        }
        return activeOrders;
    }
}