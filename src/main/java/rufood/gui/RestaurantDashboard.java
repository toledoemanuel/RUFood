// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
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
import rufood.model.users.Courier;
import rufood.model.users.Restaurant;

public class RestaurantDashboard extends DashboardPanel {
    private static final DateTimeFormatter COUPON_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Restaurant restaurant;
    private JButton ordersButton;
    private JButton pendingButton;
    private JButton acceptButton;
    private JButton rejectButton;
    private JButton dispatchButton;
    private JButton menuButton;
    private JButton addItemButton;
    private JButton editItemButton;
    private JButton removeItemButton;
    private JButton removeSectionButton;
    private JButton couponButton;
    private JButton showCouponsButton;
    private JButton removeCouponButton;
    private JButton couriersButton;
    private JButton openCloseButton;

    public RestaurantDashboard(MainFrame frame, Restaurant restaurant) {
        super(frame, restaurant);
        this.restaurant = restaurant;

        ordersButton = addButton("Ver pedidos");
        pendingButton = addButton("Pedidos pendentes");
        acceptButton = addButton("Aceitar pedido");
        rejectButton = addButton("Recusar pedido");
        dispatchButton = addButton("Pedido saiu pra entrega");
        menuButton = addButton("Ver cardapio");
        addItemButton = addButton("Adicionar item no cardapio");
        editItemButton = addButton("Editar item do cardapio");
        removeItemButton = addButton("Remover item do cardapio");
        removeSectionButton = addButton("Remover secao do cardapio");
        couponButton = addButton("Criar cupom");
        showCouponsButton = addButton("Ver cupons");
        removeCouponButton = addButton("Remover cupom");
        couriersButton = addButton("Ver motoboys disponiveis");
        openCloseButton = addButton(""); // o texto é definido em refresh()

        refresh();
    }

    @Override
    protected void buttonClicked(Object button) {
        if (button == ordersButton) {
            showOrders(frame.orderRepository.findByRestaurant(restaurant), false);
        } else if (button == pendingButton) {
            showPendingOrders(false);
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
        } else if (button == editItemButton) {
            editItem();
        } else if (button == removeItemButton) {
            removeItem();
        } else if (button == removeSectionButton) {
            removeSection();
        } else if (button == couponButton) {
            createCoupon();
        } else if (button == showCouponsButton) {
            showCoupons();
        } else if (button == removeCouponButton) {
            removeCoupon();
        } else if (button == couriersButton) {
            showAvailableCouriers();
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

    // motoboys disponíveis agora, com o frete mínimo e o volume que aceitam
    private void showAvailableCouriers() {
        List<Courier> couriers = frame.userRepository.findAvailableCouriers();
        if (couriers.isEmpty()) {
            Dialogs.message(this, "Nenhum motoboy disponivel agora.");
            return;
        }
        String text = "";
        for (Courier courier : couriers) {
            text += courier.getName() + " - frete minimo R$ " + courier.getMinDeliveryFee()
                    + " - volume maximo " + courier.getMaxVolume()
                    + " - nota " + courier.getAverageRating() + "\n";
        }
        Dialogs.message(this, text);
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
            restaurant.setFoodType(Dialogs.chooseFoodType(this, "Novo tipo de comida:"));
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
        Dialogs.message(this, menuText(restaurant));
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

    // mostra todos os itens do cardápio e retorna o escolhido
    // o diálogo devolve a posição, usamos ela para pegar o id e Menu.findItem acha o item pelo id
    private MenuItem chooseMenuItem(String question) throws ValidationException, CancelledException {
        List<String> ids = new ArrayList<>();
        List<String> options = new ArrayList<>();
        for (MenuSection section : restaurant.getMenu().getSections()) {
            for (MenuItem item : section.getItems()) {
                ids.add(item.getId());
                options.add(section.getName() + " - " + item.getName() + " - R$ " + item.getPrice());
            }
        }
        if (ids.isEmpty()) {
            throw new ValidationException("O cardapio esta vazio.");
        }
        int position = Dialogs.choose(this, question, "Cardapio", options.toArray(new String[0]));
        return restaurant.getMenu().findItem(ids.get(position));
    }

    // primeiro uma lista com o que alterar, depois o diálogo com o novo valor
    private void editItem() {
        try {
            MenuItem item = chooseMenuItem("Qual item voce quer editar?");

            String[] fields = { "Nome", "Descricao", "Preco", "Disponibilidade", "Prato do dia" };
            String field = fields[Dialogs.choose(this, "O que voce quer alterar?", "Editar item", fields)];

            if (field.equals("Nome")) {
                while (true) {
                    String name = Dialogs.askText(this, "Novo nome:", item.getName());
                    try {
                        item.setName(name);
                        break;
                    } catch (ValidationException ex) {
                        Dialogs.message(this, ex.getMessage());
                    }
                }
            } else if (field.equals("Descricao")) {
                item.setDescription(Dialogs.askText(this, "Nova descricao:", item.getDescription()));
            } else if (field.equals("Preco")) {
                item.setPrice(Dialogs.askPositiveMoney(this, "Novo preco (R$):"));
            } else if (field.equals("Disponibilidade")) {
                String[] options = { "Disponivel", "Indisponivel" };
                int chosen = Dialogs.chooseButton(this, "O item esta disponivel?", "Editar item", options);
                item.setAvailable(chosen == 0);
            } else if (field.equals("Prato do dia")) {
                String[] options = { "Sim", "Nao" };
                int chosen = Dialogs.chooseButton(this, "E prato do dia?", "Editar item", options);
                item.setDailySpecial(chosen == 0);
            }

            frame.restaurantService.updateMenuItem(restaurant, item);
            frame.save();
            Dialogs.message(this, "Item atualizado!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void removeItem() {
        try {
            MenuItem item = chooseMenuItem("Qual item voce quer remover?");
            if (!Dialogs.confirm(this, "Remover " + item.getName() + " do cardapio?", "Remover item")) {
                return;
            }
            frame.restaurantService.removeMenuItem(restaurant, item);
            frame.save();
            Dialogs.message(this, "Item removido!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    // remove uma seção inteira (com todos os seus itens)
    private void removeSection() {
        try {
            List<MenuSection> sections = restaurant.getMenu().getSections();
            if (sections.isEmpty()) {
                throw new ValidationException("O cardapio esta vazio.");
            }
            String[] options = new String[sections.size()];
            for (int i = 0; i < sections.size(); i++) {
                options[i] = sections.get(i).getName() + " (" + sections.get(i).getItems().size() + " itens)";
            }
            MenuSection section = sections.get(Dialogs.choose(this, "Qual secao voce quer remover?", "Remover secao", options));

            if (!Dialogs.confirm(this, "Remover a secao " + section.getName() + " e todos os itens dela?", "Remover secao")) {
                return;
            }
            restaurant.getMenu().removeSection(section);
            frame.userRepository.save(restaurant);
            frame.save();
            Dialogs.message(this, "Secao removida!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    // texto de um cupom, ex: "PROMO10 - 10% de desconto - pedido minimo R$ 30"
    private String couponText(Coupon coupon) {
        String discount;
        if (coupon instanceof PercentageCoupon) {
            discount = ((PercentageCoupon) coupon).getPercentage() + "% de desconto";
        } else {
            discount = "R$ " + ((FixedAmountCoupon) coupon).getDiscountAmount() + " de desconto";
        }
        LocalDate expirationDate = coupon.getExpirationDate();
        String validity = expirationDate == null ? "não informada" : expirationDate.format(COUPON_DATE_FORMAT);
        return coupon.getCode() + " - " + discount + " - pedido minimo R$ " + coupon.getMinOrderValue()
                + " - validade: " + validity;
    }

    private void showCoupons() {
        List<Coupon> coupons = restaurant.getCoupons();
        if (coupons.isEmpty()) {
            Dialogs.message(this, "Nenhum cupom criado.");
            return;
        }
        String text = "";
        for (Coupon coupon : coupons) {
            text += couponText(coupon) + "\n";
        }
        Dialogs.message(this, text);
    }

    private void removeCoupon() {
        try {
            List<Coupon> coupons = restaurant.getCoupons();
            if (coupons.isEmpty()) {
                throw new ValidationException("Nenhum cupom criado.");
            }
            String[] options = new String[coupons.size()];
            for (int i = 0; i < coupons.size(); i++) {
                options[i] = couponText(coupons.get(i));
            }
            Coupon coupon = coupons.get(Dialogs.choose(this, "Qual cupom voce quer remover?", "Remover cupom", options));

            restaurant.removeCoupon(coupon);
            frame.userRepository.save(restaurant);
            frame.save();
            Dialogs.message(this, "Cupom removido!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private LocalDate askCouponExpirationDate() throws CancelledException {
        while (true) {
            String input = Dialogs.askRequiredText(this, "Data de validade do cupom (DD/MM/AAAA):");
            try {
                LocalDate date = LocalDate.parse(input, COUPON_DATE_FORMAT);
                if (!date.isBefore(LocalDate.now())) {
                    return date;
                }
                Dialogs.message(this, "A data de validade deve ser hoje ou uma data futura.");
            } catch (DateTimeParseException e) {
                Dialogs.message(this, "Digite uma data válida no formato DD/MM/AAAA.");
            }
        }
    }

    private void createCoupon() {
        try {
            String code = askNewCouponCode();
            LocalDate expirationDate = askCouponExpirationDate();
            BigDecimal minValue = Dialogs.askMoney(this, "Valor minimo do pedido (R$):");

            // diálogo com dois botões: retorna 0 para o primeiro e 1 para o segundo
            String[] types = { "Valor fixo", "Porcentagem" };
            int type = Dialogs.chooseButton(this, "Tipo de desconto:", "Cupom", types);

            Coupon coupon;
            if (type == 0) {
                BigDecimal amount = Dialogs.askPositiveMoney(this, "Valor do desconto (R$):");
                coupon = new FixedAmountCoupon(code, minValue, true, amount, expirationDate);
            } else {
                coupon = new PercentageCoupon(code, minValue, true, askPercentage(), expirationDate);
            }

            frame.restaurantService.createCoupon(restaurant, coupon);
            frame.save();
            Dialogs.message(this, "Cupom criado!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }
}
