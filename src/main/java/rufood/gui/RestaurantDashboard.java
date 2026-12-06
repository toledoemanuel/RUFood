// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;

import rufood.exception.ValidationException;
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

    // ---------- editar conta ----------

    // as opções comuns (do DashboardPanel) + as opções do restaurante
    @Override
    protected List<String> editOptions() {
        List<String> options = super.editOptions();
        options.add("CNPJ");
        options.add("Tipo de comida");
        options.add("Horario de funcionamento");
        options.add("Maximo de pedidos");
        options.add("Endereco");
        return options;
    }

    @Override
    protected void editField(String option) throws Exception {
        if (option.equals("CNPJ")) {
            while (true) {
                String cnpj = Dialogs.askText(this, "Novo CNPJ:", restaurant.getCnpj());
                try {
                    restaurant.setCnpj(cnpj);
                    return;
                } catch (ValidationException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
        } else if (option.equals("Tipo de comida")) {
            restaurant.setFoodType(Dialogs.askRequiredText(this, "Novo tipo de comida:"));
        } else if (option.equals("Horario de funcionamento")) {
            restaurant.setOpeningHours(Dialogs.askRequiredText(this, "Novo horario de funcionamento:"));
        } else if (option.equals("Maximo de pedidos")) {
            restaurant.setMaxActiveOrders(Dialogs.askPositiveInt(this, "Novo maximo de pedidos ao mesmo tempo:"));
        } else if (option.equals("Endereco")) {
            restaurant.setAddress(Dialogs.askAddress(this));
        } else {
            // Nome, Email, Telefone e Senha são tratados pelo DashboardPanel
            super.editField(option);
        }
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
            Dialogs.showError(this, ex);
        }
    }

    private void reject() {
        try {
            Order order = chooseOrder(ordersWithStatus(OrderStatus.AWAITING_ACCEPTANCE), "Qual pedido recusar?");
            frame.orderService.rejectOrder(restaurant, order);
            frame.save();
            Dialogs.message(this, "Pedido recusado, o cliente recebeu o dinheiro de volta.");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void dispatch() {
        try {
            Order order = chooseOrder(ordersWithStatus(OrderStatus.PREPARING), "Qual pedido saiu pra entrega?");
            frame.orderService.dispatchOrder(restaurant, order);
            frame.save();
            Dialogs.message(this, "Pedido saiu pra entrega!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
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
            MenuSection section = askSection();
            MenuItem item = askItemName();
            item.setDescription(Dialogs.askText(this, "Descricao:"));
            item.setPrice(Dialogs.askPositiveMoney(this, "Preco (R$):"));
            item.setDailySpecial(Dialogs.confirm(this, "E prato do dia?", "Item"));

            frame.restaurantService.addMenuItem(restaurant, section, item);
            frame.save();
            Dialogs.message(this, "Item adicionado!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    // continua perguntando até o nome ser válido (o construtor de MenuSection valida)
    private MenuSection askSection() throws CancelledException {
        while (true) {
            String name = Dialogs.askText(this, "Nome da secao (ex: Bebidas):");
            try {
                return new MenuSection(name);
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    // cria o item só com o nome, os outros campos são definidos depois com os setters
    private MenuItem askItemName() throws CancelledException {
        while (true) {
            String name = Dialogs.askText(this, "Nome do item:");
            try {
                return new MenuItem(name, "", BigDecimal.ONE, true, false);
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    private String askNewCouponCode() throws CancelledException {
        while (true) {
            String code = Dialogs.askRequiredText(this, "Codigo do cupom:");
            if (restaurant.findCoupon(code) == null) {
                return code;
            }
            Dialogs.message(this, "Ja existe um cupom com esse codigo.");
        }
    }

    private BigDecimal askPercentage() throws CancelledException {
        while (true) {
            BigDecimal percentage = Dialogs.askPositiveMoney(this, "Porcentagem de desconto:");
            if (percentage.compareTo(new BigDecimal("100")) <= 0) {
                return percentage;
            }
            Dialogs.message(this, "A porcentagem nao pode passar de 100.");
        }
    }

    private void createCoupon() {
        try {
            String code = askNewCouponCode();
            BigDecimal minValue = Dialogs.askMoney(this, "Valor minimo do pedido (R$):");

            // diálogo com dois botões: retorna 0 para o primeiro e 1 para o segundo
            String[] types = { "Valor fixo", "Porcentagem" };
            int type = Dialogs.chooseButton(this, "Tipo de desconto:", "Cupom", types);

            Coupon coupon;
            if (type == 0) {
                BigDecimal amount = Dialogs.askPositiveMoney(this, "Valor do desconto (R$):");
                coupon = new FixedAmountCoupon(code, minValue, true, amount);
            } else {
                coupon = new PercentageCoupon(code, minValue, true, askPercentage());
            }

            frame.restaurantService.createCoupon(restaurant, coupon);
            frame.save();
            Dialogs.message(this, "Cupom criado!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }
}
