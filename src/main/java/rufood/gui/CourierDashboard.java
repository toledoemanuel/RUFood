// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import rufood.model.orders.Order;
import rufood.model.orders.OrderStatus;
import rufood.model.users.Courier;

public class CourierDashboard extends DashboardPanel {
    private Courier courier;
    private JButton availableButton;

    public CourierDashboard(MainFrame frame, Courier courier) {
        super(frame, courier);
        this.courier = courier;

        addButton("Ver pedidos disponiveis", e -> showOrders(availableOrders(), false));
        addButton("Pegar entrega", e -> takeDelivery());
        addButton("Minhas entregas", e -> showOrders(frame.orderRepository.findByCourier(courier), false));
        addButton("Finalizar entrega", e -> finishDelivery());
        addButton("Ganhos de hoje", e -> JOptionPane.showMessageDialog(this, "Voce ganhou hoje: R$ "
                + courier.calculateDailyEarnings(frame.orderRepository.findAll(), LocalDate.now())));
        availableButton = addButton("", e -> {
            courier.setAvailable(!courier.isAvailable());
            frame.userRepository.save(courier);
            frame.save();
            refresh();
        });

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

    private List<Order> availableOrders() {
        try {
            return frame.deliveryService.getAvailableOrders(courier);
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    private void takeDelivery() {
        if (!courier.isAvailable()) {
            JOptionPane.showMessageDialog(this, "Fique disponivel primeiro.");
            return;
        }
        Order order = chooseOrder(availableOrders(), "Qual entrega voce quer pegar?");
        if (order == null) return;
        try {
            frame.deliveryService.acceptDelivery(courier, order);
            frame.save();
            JOptionPane.showMessageDialog(this, "Entrega e sua! Espere o restaurante liberar o pedido.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void finishDelivery() {
        List<Order> outForDelivery = new ArrayList<>();
        for (Order o : frame.orderRepository.findByCourier(courier)) {
            if (o.getStatus() == OrderStatus.OUT_FOR_DELIVERY) outForDelivery.add(o);
        }
        Order order = chooseOrder(outForDelivery, "Qual entrega voce terminou?");
        if (order == null) return;

        String code = JOptionPane.showInputDialog(this, "Codigo de entrega que o cliente informou:");
        if (code == null) return;
        try {
            frame.deliveryService.finishDelivery(courier, order, code.trim());
            frame.save();
            JOptionPane.showMessageDialog(this, "Entrega finalizada!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
