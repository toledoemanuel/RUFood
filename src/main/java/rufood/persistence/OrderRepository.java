package rufood.persistence;

import rufood.model.orders.Order;
import rufood.model.users.Customer;

import java.util.List;
import java.util.ArrayList;

public class OrderRepository extends FileRepository<Order> {
    public List<Order> findByCustomer(Customer customer){
        List<Order> orders = findAll();
        List<Order> ordersByCustomer = new ArrayList<>();
        for(Order order : orders)
        {
            if(order.getCustomer().getId().equals(customer.getId())){ordersByCustomer.add(order);}
        }
        return ordersByCustomer;
    }
}
