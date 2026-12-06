// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import rufood.model.menus.MenuItem;
import rufood.model.menus.MenuSection;
import rufood.model.orders.Coupon;
import rufood.model.orders.FixedAmountCoupon;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.orders.PercentageCoupon;
import rufood.model.users.Restaurant;

public class RestaurantDashboard extends DashboardPanel {
    private Restaurant restaurant;
    private JButton openCloseButton;

    public RestaurantDashboard(MainFrame frame, Restaurant restaurant) {
        super(frame, restaurant);
        this.restaurant = restaurant;

        addButton("Ver pedidos", e -> showOrders(frame.orderRepository.findByRestaurant(restaurant), false));
        addButton("Aceitar pedido", e -> accept());
        addButton("Recusar pedido", e -> reject());
        addButton("Pedido saiu pra entrega", e -> dispatch());
        addButton("Ver cardapio", e -> showMenu());
        addButton("Adicionar item no cardapio", e -> addItem());
        addButton("Criar cupom", e -> createCoupon());
        openCloseButton = addButton("", e -> {
            restaurant.setOpen(!restaurant.isOpen());
            frame.userRepository.save(restaurant);
            frame.save();
            refresh();
        });

        refresh();
    }

    @Override
    public void refresh() {
        if (restaurant.isOpen()) {
            infoLabel.setText("Restaurante ABERTO   Nota: " + restaurant.getAverageRating());
            openCloseButton.setText("Fechar restaurante");
        } else {
            infoLabel.setText("Restaurante FECHADO   Nota: " + restaurant.getAverageRating());
            openCloseButton.setText("Abrir restaurante");
        }
    }

    private List<Order> ordersWithStatus(OrderStatus status) {
        List<Order> result = new ArrayList<>();
        for (Order o : frame.orderRepository.findByRestaurant(restaurant)) {
            if (o.getStatus() == status) result.add(o);
        }
        return result;
    }

    private void accept() {
        Order order = chooseOrder(ordersWithStatus(OrderStatus.AWAITING_ACCEPTANCE), "Qual pedido aceitar?");
        if (order == null) return;
        try {
            frame.orderService.acceptOrder(restaurant, order);
            frame.save();
            JOptionPane.showMessageDialog(this, "Pedido aceito!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void reject() {
        Order order = chooseOrder(ordersWithStatus(OrderStatus.AWAITING_ACCEPTANCE), "Qual pedido recusar?");
        if (order == null) return;
        try {
            frame.orderService.rejectOrder(restaurant, order);
            frame.save();
            JOptionPane.showMessageDialog(this, "Pedido recusado, o cliente recebeu o dinheiro de volta.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void dispatch() {
        Order order = chooseOrder(ordersWithStatus(OrderStatus.PREPARING), "Qual pedido saiu pra entrega?");
        if (order == null) return;
        try {
            frame.orderService.dispatchOrder(restaurant, order);
            frame.save();
            JOptionPane.showMessageDialog(this, "Pedido saiu pra entrega!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void showMenu() {
        String text = "";
        for (MenuSection section : restaurant.getMenu().getSections()) {
            text += "== " + section.getName() + " ==\n";
            for (MenuItem item : section.getItems()) {
                text += item.getName() + " - R$ " + item.getPrice();
                if (item.isDailySpecial()) text += " (prato do dia)";
                text += "\n";
            }
        }
        if (text.isEmpty()) text = "O cardapio esta vazio.";
        JOptionPane.showMessageDialog(this, text);
    }

    private void addItem() {
        try {
            String section = JOptionPane.showInputDialog(this, "Nome da secao (ex: Bebidas):");
            String name = JOptionPane.showInputDialog(this, "Nome do item:");
            String description = JOptionPane.showInputDialog(this, "Descricao:");
            BigDecimal price = new BigDecimal(JOptionPane.showInputDialog(this, "Preco (R$):"));
            boolean dailySpecial = JOptionPane.showConfirmDialog(this, "E prato do dia?", "Item",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;

            MenuItem item = new MenuItem(name, description, price, true, dailySpecial);
            frame.restaurantService.addMenuItem(restaurant, new MenuSection(section), item);
            frame.save();
            JOptionPane.showMessageDialog(this, "Item adicionado!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Preco invalido.");
        } catch (NullPointerException ex) {
            JOptionPane.showMessageDialog(this, "Cancelado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void createCoupon() {
        try {
            String code = JOptionPane.showInputDialog(this, "Codigo do cupom:");
            BigDecimal minValue = new BigDecimal(JOptionPane.showInputDialog(this, "Valor minimo do pedido (R$):"));

            String[] types = { "Valor fixo", "Porcentagem" };
            int type = JOptionPane.showOptionDialog(this, "Tipo de desconto:", "Cupom", 0,
                    JOptionPane.QUESTION_MESSAGE, null, types, types[0]);

            Coupon coupon;
            if (type == 0) {
                BigDecimal amount = new BigDecimal(JOptionPane.showInputDialog(this, "Valor do desconto (R$):"));
                coupon = new FixedAmountCoupon(code, minValue, true, amount);
            } else if (type == 1) {
                BigDecimal percentage = new BigDecimal(JOptionPane.showInputDialog(this, "Porcentagem de desconto:"));
                coupon = new PercentageCoupon(code, minValue, true, percentage);
            } else {
                return;
            }

            frame.restaurantService.createCoupon(restaurant, coupon);
            frame.save();
            JOptionPane.showMessageDialog(this, "Cupom criado!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor invalido.");
        } catch (NullPointerException ex) {
            JOptionPane.showMessageDialog(this, "Cancelado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
