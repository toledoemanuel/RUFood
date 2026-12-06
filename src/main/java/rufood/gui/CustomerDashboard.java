// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;

import rufood.exception.InvalidCouponException;
import rufood.exception.ValidationException;
import rufood.model.menus.MenuItem;
import rufood.model.orders.Coupon;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.users.Address;
import rufood.model.users.Customer;
import rufood.model.users.FoodType;
import rufood.model.users.Restaurant;

public class CustomerDashboard extends DashboardPanel {
    private Customer customer;
    private JButton listButton;
    private JButton searchNameButton;
    private JButton searchTypeButton;
    private JButton menuButton;
    private JButton orderButton;
    private JButton myOrdersButton;
    private JButton pendingButton;
    private JButton rateRestaurantButton;
    private JButton rateCourierButton;
    private JButton tipButton;
    private JButton creditButton;

    public CustomerDashboard(MainFrame frame, Customer customer) {
        super(frame, customer);
        this.customer = customer;

        listButton = addButton("Ver restaurantes");
        searchNameButton = addButton("Buscar restaurante por nome");
        searchTypeButton = addButton("Buscar por tipo de comida");
        menuButton = addButton("Ver cardapio");
        orderButton = addButton("Fazer pedido");
        myOrdersButton = addButton("Meus pedidos");
        pendingButton = addButton("Pedidos pendentes (falta avaliar)");
        rateRestaurantButton = addButton("Avaliar restaurante");
        rateCourierButton = addButton("Avaliar motoboy");
        tipButton = addButton("Dar gorjeta");
        creditButton = addButton("Adicionar saldo");

        refresh();
    }

    @Override
    protected void buttonClicked(Object button) {
        if (button == listButton) {
            listAllRestaurants();
        } else if (button == searchNameButton) {
            searchByName();
        } else if (button == searchTypeButton) {
            searchByFoodType();
        } else if (button == menuButton) {
            showMenu();
        } else if (button == orderButton) {
            placeOrder();
        } else if (button == myOrdersButton) {
            showOrders(frame.orderRepository.findByCustomer(customer), true);
        } else if (button == pendingButton) {
            showPendingOrders(true);
        } else if (button == rateRestaurantButton) {
            rateRestaurant();
        } else if (button == rateCourierButton) {
            rateCourier();
        } else if (button == tipButton) {
            giveTip();
        } else if (button == creditButton) {
            addCredit();
        }
    }

    @Override
    public void refresh() {
        infoLabel.setText("Saldo: R$ " + customer.getBalance());
    }

    // ---------- editar conta ----------

    // as opções comuns (do DashboardPanel) + as opções do cliente
    @Override
    protected List<String> editOptions() {
        List<String> options = super.editOptions();
        options.add("CPF");
        options.add("Adicionar endereco");
        // o cliente precisa manter pelo menos um endereço, então esta opção só aparece quando há dois ou mais
        if (customer.getAddresses().size() > 1) {
            options.add("Remover endereco");
        }
        return options;
    }

    @Override
    protected void editField(String option) throws Exception {
        if (option.equals("CPF")) {
            while (true) {
                String cpf = Dialogs.askText(this, "Novo CPF:", customer.getCpf());
                try {
                    customer.setCpf(cpf);
                    return;
                } catch (ValidationException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
        } else if (option.equals("Adicionar endereco")) {
            customer.addAddress(Dialogs.askAddress(this));
        } else if (option.equals("Remover endereco")) {
            Address address = chooseAddress("Qual endereco remover?");
            customer.removeAddress(address);
        } else {
            // Nome, Email, Telefone e Senha são tratados pelo DashboardPanel
            super.editField(option);
        }
    }

    // ---------- restaurantes ----------

    private void listAllRestaurants() {
        showRestaurants(frame.restaurantService.searchByName(""));
    }

    private void searchByName() {
        try {
            String name = Dialogs.askText(this, "Nome do restaurante:");
            showRestaurants(frame.restaurantService.searchByName(name));
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void searchByFoodType() {
        try {
            FoodType type = Dialogs.chooseFoodType(this, "Tipo de comida:");
            showRestaurants(frame.restaurantService.searchByFoodType(type));
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void showRestaurants(List<Restaurant> restaurants) {
        if (restaurants.isEmpty()) {
            Dialogs.message(this, "Nenhum restaurante encontrado.");
            return;
        }
        String text = "";
        for (Restaurant r : restaurants) {
            String open;
            if (r.isOpen()) {
                open = "aberto";
            } else {
                open = "fechado";
            }
            text += r.getName() + " - " + r.getFoodType() + " - " + open + " - nota " + r.getAverageRating() + "\n";
        }
        Dialogs.message(this, text);
    }

    private Restaurant chooseRestaurant() throws ValidationException, CancelledException {
        List<Restaurant> restaurants = frame.restaurantService.searchByName("");
        if (restaurants.isEmpty()) {
            throw new ValidationException("Nenhum restaurante cadastrado.");
        }
        String[] names = new String[restaurants.size()];
        for (int i = 0; i < restaurants.size(); i++) {
            names[i] = restaurants.get(i).getName();
        }
        int position = Dialogs.choose(this, "Escolha o restaurante:", "Restaurantes", names);
        return restaurants.get(position);
    }

    private void showMenu() {
        try {
            Restaurant r = chooseRestaurant();
            Dialogs.message(this, menuText(r));
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    // ---------- pedido ----------

    private void placeOrder() {
        try {
            Restaurant r = chooseRestaurant();
            if (!frame.restaurantService.isAcceptingOrders(r)) {
                throw new ValidationException("Esse restaurante nao esta aceitando pedidos agora.");
            }
            List<MenuItem> items = r.getMenu().getAvailableItems();
            if (items.isEmpty()) {
                throw new ValidationException("Esse restaurante nao tem itens disponiveis.");
            }

            Address address = chooseAddress("Endereco de entrega:");

            // o pedido é criado com o primeiro item, os outros são adicionados depois
            List<MenuItem> dailySpecials = r.getMenu().getDailySpecials();
            MenuItem item = chooseItem(items, dailySpecials);
            int quantity = Dialogs.askPositiveInt(this, "Quantidade:", "1");
            Order order = new Order(customer, r, address, item, quantity);

            while (Dialogs.confirm(this, "Quer adicionar mais um item?", "Pedido")) {
                item = chooseItem(items, dailySpecials);
                quantity = Dialogs.askPositiveInt(this, "Quantidade:", "1");
                order.addItem(item, quantity);
            }

            applyCoupon(order, r);

            // resumo do pedido: se houver cupom, ele pode ser removido antes de confirmar
            while (true) {
                String summary = "Subtotal: R$ " + order.getSubtotal()
                        + "\nFrete: R$ " + order.getDeliveryFee()
                        + "\nDesconto: R$ " + order.getDiscount()
                        + "\nTotal: R$ " + order.calculateTotal()
                        + "\n\nConfirmar pedido?";

                String[] buttons;
                if (order.getCoupon() != null) {
                    buttons = new String[] { "Confirmar", "Remover cupom", "Cancelar" };
                } else {
                    buttons = new String[] { "Confirmar", "Cancelar" };
                }
                String chosen = buttons[Dialogs.chooseButton(this, summary, "Pedido", buttons)];

                if (chosen.equals("Confirmar")) {
                    break;
                } else if (chosen.equals("Remover cupom")) {
                    order.removeCoupon();
                } else {
                    return;
                }
            }

            frame.orderService.placeOrder(order);
            frame.save();
            Dialogs.message(this, "Pedido feito! Seu codigo de entrega e " + order.getDeliveryCode());
            refresh();
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private Address chooseAddress(String question) throws CancelledException {
        List<Address> addresses = customer.getAddresses();
        String[] options = new String[addresses.size()];
        for (int i = 0; i < addresses.size(); i++) {
            options[i] = addresses.get(i).toString();
        }
        int position = Dialogs.choose(this, question, "Enderecos", options);
        return addresses.get(position);
    }

    private MenuItem chooseItem(List<MenuItem> items, List<MenuItem> dailySpecials) throws CancelledException {
        String[] options = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            options[i] = items.get(i).getName() + " - R$ " + items.get(i).getPrice();
            if (dailySpecials.contains(items.get(i))) {
                options[i] = "\u2605 " + options[i]; // estrela para os pratos do dia
            }
        }
        int position = Dialogs.choose(this, "Escolha o item:", "Pedido", options);
        return items.get(position);
    }

    // continua pedindo o cupom até ele funcionar ou o campo ficar vazio (sem cupom)
    private void applyCoupon(Order order, Restaurant r) throws Exception {
        while (true) {
            String code = Dialogs.askText(this, "Codigo do cupom (deixe vazio se nao tiver):");
            if (code.isBlank()) {
                return;
            }
            Coupon coupon = r.findCoupon(code);
            if (coupon == null) {
                Dialogs.message(this, "Cupom nao encontrado.");
            } else {
                try {
                    order.applyCoupon(coupon);
                    return;
                } catch (InvalidCouponException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
        }
    }

    // ---------- depois da entrega ----------

    // só é possível avaliar e dar gorjeta em pedidos entregues
    private List<Order> deliveredOrders() {
        List<Order> delivered = new ArrayList<>();
        for (Order o : frame.orderRepository.findByCustomer(customer)) {
            if (o.getStatus() == OrderStatus.DELIVERED) {
                delivered.add(o);
            }
        }
        return delivered;
    }

    // pedidos entregues cujo restaurante ainda não foi avaliado
    private List<Order> ordersToRateRestaurant() {
        List<Order> result = new ArrayList<>();
        for (Order o : deliveredOrders()) {
            if (o.getRestaurantRating() == null) {
                result.add(o);
            }
        }
        return result;
    }

    // pedidos entregues com um motoboy que ainda não foi avaliado
    private List<Order> ordersToRateCourier() {
        List<Order> result = new ArrayList<>();
        for (Order o : deliveredOrders()) {
            if (o.getCourier() != null && o.getCourierRating() == null) {
                result.add(o);
            }
        }
        return result;
    }

    private void rateRestaurant() {
        try {
            Order order = chooseOrder(ordersToRateRestaurant(), "Qual pedido voce quer avaliar?");
            int stars = Dialogs.askIntBetween(this, "Quantas estrelas (1 a 5)?", 1, 5);
            String comment = Dialogs.askText(this, "Comentario:");
            frame.restaurantService.rateRestaurant(customer, order, stars, comment);
            frame.save();
            Dialogs.message(this, "Obrigado pela avaliacao!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void rateCourier() {
        try {
            Order order = chooseOrder(ordersToRateCourier(), "Qual pedido voce quer avaliar?");
            int stars = Dialogs.askIntBetween(this, "Quantas estrelas (1 a 5)?", 1, 5);
            String comment = Dialogs.askText(this, "Comentario:");
            frame.deliveryService.rateCourier(customer, order, stars, comment);
            frame.save();
            Dialogs.message(this, "Obrigado pela avaliacao!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void giveTip() {
        try {
            Order order = chooseOrder(deliveredOrders(), "Pra qual pedido e a gorjeta?");
            BigDecimal amount = askAmountInsideBalance("Valor da gorjeta (R$):");
            frame.deliveryService.giveTip(customer, order, amount);
            frame.save();
            Dialogs.message(this, "Gorjeta enviada!");
            refresh();
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    // continua perguntando até o valor não ser maior que o saldo
    private BigDecimal askAmountInsideBalance(String question) throws CancelledException {
        while (true) {
            BigDecimal amount = Dialogs.askPositiveMoney(this, question);
            if (amount.compareTo(customer.getBalance()) <= 0) {
                return amount;
            }
            Dialogs.message(this, "Saldo insuficiente. Seu saldo e R$ " + customer.getBalance());
        }
    }

    private void addCredit() {
        try {
            BigDecimal amount = Dialogs.askPositiveMoney(this, "Quanto quer adicionar (R$)?");
            customer.addCredit(amount);
            frame.userRepository.save(customer);
            frame.save();
            refresh();
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }
}
