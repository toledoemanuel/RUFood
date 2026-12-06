// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import rufood.model.menus.MenuItem;
import rufood.model.menus.MenuSection;
import rufood.model.orders.Coupon;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.users.Address;
import rufood.model.users.Customer;
import rufood.model.users.Restaurant;

public class CustomerDashboard extends DashboardPanel {
    private Customer customer;

    public CustomerDashboard(MainFrame frame, Customer customer) {
        super(frame, customer);
        this.customer = customer;

        addButton("Ver restaurantes", e -> listRestaurants(frame.restaurantService.searchByName("")));
        addButton("Buscar restaurante por nome", e -> {
            String name = JOptionPane.showInputDialog(this, "Nome do restaurante:");
            if (name != null) listRestaurants(frame.restaurantService.searchByName(name));
        });
        addButton("Buscar por tipo de comida", e -> {
            String type = JOptionPane.showInputDialog(this, "Tipo de comida:");
            if (type != null) listRestaurants(frame.restaurantService.searchByFoodType(type));
        });
        addButton("Ver cardapio", e -> showMenu());
        addButton("Fazer pedido", e -> placeOrder());
        addButton("Meus pedidos", e -> showOrders(frame.orderRepository.findByCustomer(customer), true));
        addButton("Avaliar restaurante", e -> rate(true));
        addButton("Avaliar motoboy", e -> rate(false));
        addButton("Dar gorjeta", e -> giveTip());
        addButton("Adicionar saldo", e -> addCredit());

        refresh();
    }

    @Override
    public void refresh() {
        infoLabel.setText("Saldo: R$ " + customer.getBalance());
    }

    private void listRestaurants(List<Restaurant> restaurants) {
        if (restaurants.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum restaurante encontrado.");
            return;
        }
        String text = "";
        for (Restaurant r : restaurants) {
            String open = r.isOpen() ? "aberto" : "fechado";
            text += r.getName() + " - " + r.getFoodType() + " - " + open + " - nota " + r.getAverageRating() + "\n";
        }
        JOptionPane.showMessageDialog(this, text);
    }

    private Restaurant chooseRestaurant() {
        List<Restaurant> restaurants = frame.restaurantService.searchByName("");
        if (restaurants.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum restaurante cadastrado.");
            return null;
        }
        String[] names = new String[restaurants.size()];
        for (int i = 0; i < restaurants.size(); i++) {
            names[i] = restaurants.get(i).getName();
        }
        String chosen = (String) JOptionPane.showInputDialog(this, "Escolha o restaurante:", "Restaurantes",
                JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        if (chosen == null) return null;
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(chosen)) return restaurants.get(i);
        }
        return null;
    }

    private void showMenu() {
        Restaurant r = chooseRestaurant();
        if (r == null) return;

        String text = "Cardapio de " + r.getName() + "\n\n";
        for (MenuSection section : r.getMenu().getSections()) {
            text += "== " + section.getName() + " ==\n";
            for (MenuItem item : section.getItems()) {
                text += item.getName() + " - R$ " + item.getPrice();
                if (item.isDailySpecial()) text += " (prato do dia!)";
                if (!item.isAvailable()) text += " (indisponivel)";
                text += "\n";
            }
        }
        JOptionPane.showMessageDialog(this, text);
    }

    private void placeOrder() {
        Restaurant r = chooseRestaurant();
        if (r == null) return;

        if (!frame.restaurantService.isAcceptingOrders(r)) {
            JOptionPane.showMessageDialog(this, "Esse restaurante nao esta aceitando pedidos agora.");
            return;
        }

        List<MenuItem> items = r.getMenu().getAvailableItems();
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Esse restaurante nao tem itens disponiveis.");
            return;
        }

        try {
            Object[] addresses = customer.getAddresses().toArray();
            Address address = (Address) JOptionPane.showInputDialog(this, "Endereco de entrega:", "Pedido",
                    JOptionPane.QUESTION_MESSAGE, null, addresses, addresses[0]);
            if (address == null) return;

            MenuItem item = chooseItem(items);
            if (item == null) return;
            int quantity = Integer.parseInt(JOptionPane.showInputDialog(this, "Quantidade:", "1"));
            Order order = new Order(customer, r, address, item, quantity);

            while (JOptionPane.showConfirmDialog(this, "Quer adicionar mais um item?", "Pedido",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                item = chooseItem(items);
                if (item == null) break;
                quantity = Integer.parseInt(JOptionPane.showInputDialog(this, "Quantidade:", "1"));
                order.addItem(item, quantity);
            }

            String code = JOptionPane.showInputDialog(this, "Codigo do cupom (deixe vazio se nao tiver):");
            if (code != null && !code.isBlank()) {
                Coupon coupon = r.findCoupon(code);
                if (coupon == null) {
                    JOptionPane.showMessageDialog(this, "Cupom nao encontrado, o pedido vai sem cupom.");
                } else {
                    order.applyCoupon(coupon);
                }
            }

            String summary = "Subtotal: R$ " + order.getSubtotal()
                    + "\nFrete: R$ " + order.getDeliveryFee()
                    + "\nDesconto: R$ " + order.getDiscount()
                    + "\nTotal: R$ " + order.calculateTotal()
                    + "\n\nConfirmar pedido?";
            if (JOptionPane.showConfirmDialog(this, summary, "Pedido", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

            frame.orderService.placeOrder(order);
            frame.save();
            JOptionPane.showMessageDialog(this, "Pedido feito! Seu codigo de entrega e " + order.getDeliveryCode());
            refresh();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade invalida.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private MenuItem chooseItem(List<MenuItem> items) {
        String[] names = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            names[i] = items.get(i).getName() + " - R$ " + items.get(i).getPrice();
        }
        String chosen = (String) JOptionPane.showInputDialog(this, "Escolha o item:", "Pedido",
                JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        if (chosen == null) return null;
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(chosen)) return items.get(i);
        }
        return null;
    }

    // só é possível avaliar e dar gorjeta em pedidos entregues
    private List<Order> deliveredOrders() {
        List<Order> delivered = new ArrayList<>();
        for (Order o : frame.orderRepository.findByCustomer(customer)) {
            if (o.getStatus() == OrderStatus.DELIVERED) delivered.add(o);
        }
        return delivered;
    }

    private void rate(boolean restaurant) {
        Order order = chooseOrder(deliveredOrders(), "Qual pedido voce quer avaliar?");
        if (order == null) return;

        try {
            int stars = Integer.parseInt(JOptionPane.showInputDialog(this, "Quantas estrelas (1 a 5)?"));
            String comment = JOptionPane.showInputDialog(this, "Comentario:");
            if (restaurant) {
                frame.restaurantService.rateRestaurant(customer, order, stars, comment);
            } else {
                frame.deliveryService.rateCourier(customer, order, stars, comment);
            }
            frame.save();
            JOptionPane.showMessageDialog(this, "Obrigado pela avaliacao!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Numero invalido.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void giveTip() {
        Order order = chooseOrder(deliveredOrders(), "Pra qual pedido e a gorjeta?");
        if (order == null) return;

        try {
            BigDecimal amount = new BigDecimal(JOptionPane.showInputDialog(this, "Valor da gorjeta (R$):"));
            frame.deliveryService.giveTip(customer, order, amount);
            frame.save();
            JOptionPane.showMessageDialog(this, "Gorjeta enviada!");
            refresh();
        } catch (NumberFormatException | NullPointerException ex) {
            JOptionPane.showMessageDialog(this, "Valor invalido.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void addCredit() {
        try {
            BigDecimal amount = new BigDecimal(JOptionPane.showInputDialog(this, "Quanto quer adicionar (R$)?"));
            customer.addCredit(amount);
            frame.userRepository.save(customer);
            frame.save();
            refresh();
        } catch (NumberFormatException | NullPointerException ex) {
            JOptionPane.showMessageDialog(this, "Valor invalido.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
