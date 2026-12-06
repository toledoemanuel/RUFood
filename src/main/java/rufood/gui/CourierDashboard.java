// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;

import rufood.exception.InvalidDeliveryCodeException;
import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.users.Courier;

public class CourierDashboard extends DashboardPanel {
    private Courier courier;
    private JButton availableOrdersButton;
    private JButton takeButton;
    private JButton myDeliveriesButton;
    private JButton pendingButton;
    private JButton finishButton;
    private JButton earningsButton;
    private JButton availableButton;

    public CourierDashboard(MainFrame frame, Courier courier) {
        super(frame, courier);
        this.courier = courier;

        availableOrdersButton = addButton("Ver pedidos disponiveis");
        takeButton = addButton("Pegar entrega");
        myDeliveriesButton = addButton("Minhas entregas");
        pendingButton = addButton("Entregas pendentes");
        finishButton = addButton("Finalizar entrega");
        earningsButton = addButton("Ganhos de hoje");
        availableButton = addButton(""); // o texto é definido em refresh()

        refresh();
    }

    @Override
    protected void buttonClicked(Object button) {
        if (button == availableOrdersButton) {
            showAvailableOrders();
        } else if (button == takeButton) {
            takeDelivery();
        } else if (button == myDeliveriesButton) {
            showOrders(frame.orderRepository.findByCourier(courier), false);
        } else if (button == pendingButton) {
            showPendingOrders(false);
        } else if (button == finishButton) {
            finishDelivery();
        } else if (button == earningsButton) {
            showTodayEarnings();
        } else if (button == availableButton) {
            changeAvailability();
        }
    }

    @Override
    public void refresh() {
        if (courier.isAvailable()) {
            infoLabel.setText("Voce esta DISPONIVEL   Nota: " + courier.getAverageRating());
            availableButton.setText("Ficar indisponivel");
        } else {
            infoLabel.setText("Voce esta INDISPONIVEL   Nota: " + courier.getAverageRating());
            availableButton.setText("Ficar disponivel");
        }
    }

    // ---------- editar conta ----------

    // as opções comuns (do DashboardPanel) + as opções do motoboy
    @Override
    protected List<String> editOptions() {
        List<String> options = super.editOptions();
        options.add("CPF");
        options.add("Frete minimo");
        options.add("Volume maximo");
        return options;
    }

    @Override
    protected void editField(String option) throws Exception {
        if (option.equals("CPF")) {
            while (true) {
                String cpf = Dialogs.askText(this, "Novo CPF:", courier.getCpf());
                try {
                    courier.setCpf(cpf);
                    return;
                } catch (ValidationException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
        } else if (option.equals("Frete minimo")) {
            courier.setMinDeliveryFee(Dialogs.askPositiveMoney(this, "Novo frete minimo (R$):"));
        } else if (option.equals("Volume maximo")) {
            courier.setMaxVolume(Dialogs.askPositiveInt(this, "Novo volume maximo:"));
        } else {
            // Nome, Email, Telefone e Senha são tratados pelo DashboardPanel
            super.editField(option);
        }
    }

    private void changeAvailability() {
        courier.setAvailable(!courier.isAvailable());
        frame.userRepository.save(courier);
        frame.save();
        refresh();
    }

    private void showTodayEarnings() {
        BigDecimal earnings = courier.calculateDailyEarnings(frame.orderRepository.findAll(), LocalDate.now());
        Dialogs.message(this, "Voce ganhou hoje: R$ " + earnings);
    }

    private void showAvailableOrders() {
        try {
            showOrders(frame.deliveryService.getAvailableOrders(courier), false);
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void takeDelivery() {
        try {
            if (!courier.isAvailable()) {
                throw new ValidationException("Fique disponivel primeiro.");
            }
            List<Order> available = frame.deliveryService.getAvailableOrders(courier);
            Order order = chooseOrder(available, "Qual entrega voce quer pegar?");
            frame.deliveryService.acceptDelivery(courier, order);
            frame.save();
            Dialogs.message(this, "Entrega e sua! Espere o restaurante liberar o pedido.");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void finishDelivery() {
        try {
            List<Order> outForDelivery = new ArrayList<>();
            for (Order o : frame.orderRepository.findByCourier(courier)) {
                if (o.getStatus() == OrderStatus.OUT_FOR_DELIVERY) {
                    outForDelivery.add(o);
                }
            }
            Order order = chooseOrder(outForDelivery, "Qual entrega voce terminou?");

            // continua pedindo o código até estar certo ou o usuário cancelar
            while (true) {
                String code = Dialogs.askText(this, "Codigo de entrega que o cliente informou:");
                try {
                    frame.deliveryService.finishDelivery(courier, order, code.trim());
                    break;
                } catch (InvalidDeliveryCodeException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
            frame.save();
            Dialogs.message(this, "Entrega finalizada!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }
}
