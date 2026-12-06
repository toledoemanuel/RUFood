// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import rufood.model.menus.MenuItem;
import rufood.model.menus.MenuSection;
import rufood.model.orders.Coupon;
import rufood.model.orders.Order;
import rufood.model.users.Address;
import rufood.model.users.Customer;
import rufood.model.users.Restaurant;

public class CustomerDashboard extends DashboardPanel {
    private Customer customer;

    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> restaurantList = new JList<>(listModel);
    private List<Restaurant> restaurants = new ArrayList<>();
    private JTextField searchField = new JTextField(15);

    private OrderTableModel ordersModel = new OrderTableModel(true);
    private JTable ordersTable = new JTable(ordersModel);

    public CustomerDashboard(MainFrame frame, Customer customer) {
        super(frame, customer);
        this.customer = customer;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Restaurantes", createRestaurantsTab());
        tabs.addTab("Meus pedidos", createOrdersTab());
        add(tabs, BorderLayout.CENTER);

        refresh();
    }

    private JPanel createRestaurantsTab() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton nameButton = new JButton("Buscar por nome");
        JButton typeButton = new JButton("Buscar por tipo de comida");
        search.add(searchField);
        search.add(nameButton);
        search.add(typeButton);
        panel.add(search, BorderLayout.NORTH);

        panel.add(new JScrollPane(restaurantList), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton menuButton = new JButton("Ver cardapio");
        JButton orderButton = new JButton("Fazer pedido");
        buttons.add(menuButton);
        buttons.add(orderButton);
        panel.add(buttons, BorderLayout.SOUTH);

        nameButton.addActionListener(e -> showRestaurants(frame.restaurantService.searchByName(searchField.getText())));
        typeButton.addActionListener(e -> showRestaurants(frame.restaurantService.searchByFoodType(searchField.getText())));
        menuButton.addActionListener(e -> showMenu());
        orderButton.addActionListener(e -> placeOrder());

        return panel;
    }

    private JPanel createOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton rateRestaurantButton = new JButton("Avaliar restaurante");
        JButton rateCourierButton = new JButton("Avaliar motoboy");
        JButton tipButton = new JButton("Dar gorjeta");
        JButton creditButton = new JButton("Adicionar saldo");
        JButton refreshButton = new JButton("Atualizar");
        buttons.add(rateRestaurantButton);
        buttons.add(rateCourierButton);
        buttons.add(tipButton);
        buttons.add(creditButton);
        buttons.add(refreshButton);
        panel.add(buttons, BorderLayout.SOUTH);

        rateRestaurantButton.addActionListener(e -> rate(true));
        rateCourierButton.addActionListener(e -> rate(false));
        tipButton.addActionListener(e -> giveTip());
        creditButton.addActionListener(e -> addCredit());
        refreshButton.addActionListener(e -> refresh());

        return panel;
    }

    @Override
    public void refresh() {
        infoLabel.setText("Saldo: R$ " + customer.getBalance());
        showRestaurants(frame.restaurantService.searchByName(""));
        ordersModel.setOrders(frame.orderRepository.findByCustomer(customer));
    }

    private void showRestaurants(List<Restaurant> result) {
        restaurants = result;
        listModel.clear();
        for (Restaurant r : result) {
            String open = r.isOpen() ? "aberto" : "fechado";
            listModel.addElement(r.getName() + " - " + r.getFoodType() + " (" + open + ") - nota " + r.getAverageRating());
        }
    }

    private Restaurant selectedRestaurant() {
        int i = restaurantList.getSelectedIndex();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um restaurante primeiro.");
            return null;
        }
        return restaurants.get(i);
    }

    private Order selectedOrder() {
        Order order = ordersModel.getOrder(ordersTable.getSelectedRow());
        if (order == null) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido primeiro.");
        }
        return order;
    }

    private void showMenu() {
        Restaurant r = selectedRestaurant();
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
        Restaurant r = selectedRestaurant();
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
            // escolhe o endereco
            Object[] addresses = customer.getAddresses().toArray();
            Address address = (Address) JOptionPane.showInputDialog(this, "Endereco de entrega:", "Pedido",
                    JOptionPane.QUESTION_MESSAGE, null, addresses, addresses[0]);
            if (address == null) return;

            // primeiro item
            MenuItem item = chooseItem(items);
            if (item == null) return;
            int quantity = Integer.parseInt(JOptionPane.showInputDialog(this, "Quantidade:", "1"));
            Order order = new Order(customer, r, address, item, quantity);

            // mais itens
            while (JOptionPane.showConfirmDialog(this, "Quer adicionar mais um item?") == JOptionPane.YES_OPTION) {
                item = chooseItem(items);
                if (item == null) break;
                quantity = Integer.parseInt(JOptionPane.showInputDialog(this, "Quantidade:", "1"));
                order.addItem(item, quantity);
            }

            // cupom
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
            if (JOptionPane.showConfirmDialog(this, summary) != JOptionPane.YES_OPTION) return;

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

    private void rate(boolean restaurant) {
        Order order = selectedOrder();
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
        Order order = selectedOrder();
        if (order == null) return;

        try {
            BigDecimal amount = new BigDecimal(JOptionPane.showInputDialog(this, "Valor da gorjeta (R$):"));
            frame.deliveryService.giveTip(customer, order, amount);
            frame.save();
            JOptionPane.showMessageDialog(this, "Gorjeta enviada!");
            refresh();
        } catch (NumberFormatException ex) {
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
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor invalido.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
