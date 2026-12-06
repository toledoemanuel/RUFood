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
    private JButton ordersButton;
    private JButton acceptButton;
    private JButton rejectButton;
    private JButton dispatchButton;
    private JButton menuButton;
    private JButton addItemButton;
    private JButton couponButton;
    private JButton openCloseButton;

    public RestaurantDashboard(MainFrame frame, Restaurant restaurant) {
        super(frame, restaurant);
        this.restaurant = restaurant;

        ordersButton = addButton("Ver pedidos");
        acceptButton = addButton("Aceitar pedido");
        rejectButton = addButton("Recusar pedido");
        dispatchButton = addButton("Pedido saiu pra entrega");
        menuButton = addButton("Ver cardapio");
        addItemButton = addButton("Adicionar item no cardapio");
        couponButton = addButton("Criar cupom");
        openCloseButton = addButton(""); // o texto é definido em refresh()

        refresh();
    }

    @Override
    protected void buttonClicked(Object button) {
        if (button == ordersButton) {
            showOrders(frame.orderRepository.findByRestaurant(restaurant), false);
        } else if (button == acceptButton) {
            accept();
        } else if (button == rejectButton) {
            reject();
        } else if (button == dispatchButton) {
            dispatch();
        } else if (button == menuButton) {
            showMenu();
        } else if (button == addItemButton) {
            addItem();
        } else if (button == couponButton) {
            createCoupon();
        } else if (button == openCloseButton) {
            openOrClose();
        }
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

    private void openOrClose() {
        restaurant.setOpen(!restaurant.isOpen());
        frame.userRepository.save(restaurant);
        frame.save();
        refresh();
    }

    // ---------- pedidos ----------

    private List<Order> ordersWithStatus(OrderStatus status) {
        List<Order> result = new ArrayList<>();
        for (Order o : frame.orderRepository.findByRestaurant(restaurant)) {
            if (o.getStatus() == status) {
                result.add(o);
            }
        }
        return result;
    }

    private void accept() {
        try {
            Order order = chooseOrder(ordersWithStatus(OrderStatus.AWAITING_ACCEPTANCE), "Qual pedido aceitar?");
            frame.orderService.acceptOrder(restaurant, order);
            frame.save();
            Dialogs.message(this, "Pedido aceito!");
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }

    private void reject() {
        try {
            Order order = chooseOrder(ordersWithStatus(OrderStatus.AWAITING_ACCEPTANCE), "Qual pedido recusar?");
            frame.orderService.rejectOrder(restaurant, order);
            frame.save();
            Dialogs.message(this, "Pedido recusado, o cliente recebeu o dinheiro de volta.");
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }

    private void dispatch() {
        try {
            Order order = chooseOrder(ordersWithStatus(OrderStatus.PREPARING), "Qual pedido saiu pra entrega?");
            frame.orderService.dispatchOrder(restaurant, order);
            frame.save();
            Dialogs.message(this, "Pedido saiu pra entrega!");
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }

    // ---------- cardápio e cupons ----------

    private void showMenu() {
        String text = "";
        for (MenuSection section : restaurant.getMenu().getSections()) {
            text += "== " + section.getName() + " ==\n";
            for (MenuItem item : section.getItems()) {
                text += item.getName() + " - R$ " + item.getPrice();
                if (item.isDailySpecial()) {
                    text += " (prato do dia)";
                }
                text += "\n";
            }
        }
        if (text.isEmpty()) {
            text = "O cardapio esta vazio.";
        }
        Dialogs.message(this, text);
    }

    private void addItem() {
        try {
            String section = Dialogs.askText(this, "Nome da secao (ex: Bebidas):");
            String name = Dialogs.askText(this, "Nome do item:");
            String description = Dialogs.askText(this, "Descricao:");
            BigDecimal price = Dialogs.askMoney(this, "Preco (R$):");
            boolean dailySpecial = Dialogs.confirm(this, "E prato do dia?", "Item");

            MenuItem item = new MenuItem(name, description, price, true, dailySpecial);
            frame.restaurantService.addMenuItem(restaurant, new MenuSection(section), item);
            frame.save();
            Dialogs.message(this, "Item adicionado!");
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }

    private void createCoupon() {
        try {
            String code = Dialogs.askText(this, "Codigo do cupom:");
            BigDecimal minValue = Dialogs.askMoney(this, "Valor minimo do pedido (R$):");

            // diálogo com dois botões: retorna 0 para o primeiro e 1 para o segundo
            String[] types = { "Valor fixo", "Porcentagem" };
            int type = JOptionPane.showOptionDialog(this, "Tipo de desconto:", "Cupom", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE, null, types, types[0]);

            Coupon coupon;
            if (type == 0) {
                BigDecimal amount = Dialogs.askMoney(this, "Valor do desconto (R$):");
                coupon = new FixedAmountCoupon(code, minValue, true, amount);
            } else if (type == 1) {
                BigDecimal percentage = Dialogs.askMoney(this, "Porcentagem de desconto:");
                coupon = new PercentageCoupon(code, minValue, true, percentage);
            } else {
                return;
            }

            frame.restaurantService.createCoupon(restaurant, coupon);
            frame.save();
            Dialogs.message(this, "Cupom criado!");
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }
}
