// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.BorderLayout;
import java.math.BigDecimal;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import rufood.model.menus.MenuItem;
import rufood.model.menus.MenuSection;
import rufood.model.orders.Coupon;
import rufood.model.orders.FixedAmountCoupon;
import rufood.model.orders.Order;
import rufood.model.orders.PercentageCoupon;
import rufood.model.users.Restaurant;

public class RestaurantDashboard extends DashboardPanel {
    private Restaurant restaurant;
    private OrderTableModel ordersModel = new OrderTableModel(false);
    private JTable ordersTable = new JTable(ordersModel);
    private JButton openCloseButton = new JButton();

    public RestaurantDashboard(MainFrame frame, Restaurant restaurant) {
        super(frame, restaurant);
        this.restaurant = restaurant;

        add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton acceptButton = new JButton("Aceitar");
        JButton rejectButton = new JButton("Recusar");
        JButton dispatchButton = new JButton("Saiu pra entrega");
        JButton itemButton = new JButton("Adicionar item");
        JButton couponButton = new JButton("Criar cupom");
        JButton refreshButton = new JButton("Atualizar");
        buttons.add(acceptButton);
        buttons.add(rejectButton);
        buttons.add(dispatchButton);
        buttons.add(itemButton);
        buttons.add(couponButton);
        buttons.add(openCloseButton);
        buttons.add(refreshButton);
        add(buttons, BorderLayout.SOUTH);

        acceptButton.addActionListener(e -> {
            Order order = selectedOrder();
            if (order == null) return;
            try {
                frame.orderService.acceptOrder(restaurant, order);
                frame.save();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        rejectButton.addActionListener(e -> {
            Order order = selectedOrder();
            if (order == null) return;
            try {
                frame.orderService.rejectOrder(restaurant, order);
                frame.save();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        dispatchButton.addActionListener(e -> {
            Order order = selectedOrder();
            if (order == null) return;
            try {
                frame.orderService.dispatchOrder(restaurant, order);
                frame.save();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        openCloseButton.addActionListener(e -> {
            restaurant.setOpen(!restaurant.isOpen());
            frame.userRepository.save(restaurant);
            frame.save();
            refresh();
        });

        itemButton.addActionListener(e -> addItem());
        couponButton.addActionListener(e -> createCoupon());
        refreshButton.addActionListener(e -> refresh());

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
        ordersModel.setOrders(frame.orderRepository.findByRestaurant(restaurant));
    }

    private Order selectedOrder() {
        Order order = ordersModel.getOrder(ordersTable.getSelectedRow());
        if (order == null) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido primeiro.");
        }
        return order;
    }

    private void addItem() {
        try {
            String section = JOptionPane.showInputDialog(this, "Nome da secao (ex: Bebidas):");
            String name = JOptionPane.showInputDialog(this, "Nome do item:");
            String description = JOptionPane.showInputDialog(this, "Descricao:");
            BigDecimal price = new BigDecimal(JOptionPane.showInputDialog(this, "Preco (R$):"));
            boolean dailySpecial = JOptionPane.showConfirmDialog(this, "E prato do dia?") == JOptionPane.YES_OPTION;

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
