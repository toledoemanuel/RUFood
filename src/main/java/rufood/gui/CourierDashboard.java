// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;

import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.users.Courier;

public class CourierDashboard extends DashboardPanel {
    private Courier courier;
    private JButton availableButton;

    public CourierDashboard(MainFrame frame, Courier courier) {
        super(frame, courier);
        this.courier = courier;

        addButton("Ver pedidos disponiveis", e -> showAvailableOrders());
        addButton("Pegar entrega", e -> takeDelivery());
        addButton("Minhas entregas", e -> showOrders(frame.orderRepository.findByCourier(courier), false));
        addButton("Finalizar entrega", e -> finishDelivery());
        addButton("Ganhos de hoje", e -> showTodayEarnings());
        availableButton = addButton("", e -> changeAvailability());

        refresh();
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
            Dialogs.message(this, ex.getMessage());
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
            Dialogs.message(this, ex.getMessage());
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
            String code = Dialogs.askText(this, "Codigo de entrega que o cliente informou:");
            frame.deliveryService.finishDelivery(courier, order, code.trim());
            frame.save();
            Dialogs.message(this, "Entrega finalizada!");
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }
}
