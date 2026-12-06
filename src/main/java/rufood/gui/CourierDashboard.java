// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.BorderLayout;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

import rufood.model.orders.Order;
import rufood.model.users.Courier;

public class CourierDashboard extends DashboardPanel {
    private Courier courier;

    private OrderTableModel availableModel = new OrderTableModel(false);
    private JTable availableTable = new JTable(availableModel);
    private OrderTableModel myOrdersModel = new OrderTableModel(false);
    private JTable myOrdersTable = new JTable(myOrdersModel);
    private JButton availableButton = new JButton();

    public CourierDashboard(MainFrame frame, Courier courier) {
        super(frame, courier);
        this.courier = courier;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pedidos disponiveis", new JScrollPane(availableTable));
        tabs.addTab("Minhas entregas", new JScrollPane(myOrdersTable));
        add(tabs, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton acceptButton = new JButton("Pegar entrega");
        JButton finishButton = new JButton("Finalizar entrega");
        JButton earningsButton = new JButton("Ganhos de hoje");
        JButton refreshButton = new JButton("Atualizar");
        buttons.add(acceptButton);
        buttons.add(finishButton);
        buttons.add(earningsButton);
        buttons.add(availableButton);
        buttons.add(refreshButton);
        add(buttons, BorderLayout.SOUTH);

        acceptButton.addActionListener(e -> {
            Order order = availableModel.getOrder(availableTable.getSelectedRow());
            if (order == null) {
                JOptionPane.showMessageDialog(this, "Selecione um pedido na aba de disponiveis.");
                return;
            }
            try {
                frame.deliveryService.acceptDelivery(courier, order);
                frame.save();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        finishButton.addActionListener(e -> {
            Order order = myOrdersModel.getOrder(myOrdersTable.getSelectedRow());
            if (order == null) {
                JOptionPane.showMessageDialog(this, "Selecione um pedido na aba minhas entregas.");
                return;
            }
            String code = JOptionPane.showInputDialog(this, "Codigo de entrega que o cliente informou:");
            if (code == null) return;
            try {
                frame.deliveryService.finishDelivery(courier, order, code.trim());
                frame.save();
                JOptionPane.showMessageDialog(this, "Entrega finalizada!");
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        earningsButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Voce ganhou hoje: R$ "
                    + courier.calculateDailyEarnings(frame.orderRepository.findAll(), LocalDate.now()));
        });

        availableButton.addActionListener(e -> {
            courier.setAvailable(!courier.isAvailable());
            frame.userRepository.save(courier);
            frame.save();
            refresh();
        });

        refreshButton.addActionListener(e -> refresh());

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

        try {
            availableModel.setOrders(frame.deliveryService.getAvailableOrders(courier));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        myOrdersModel.setOrders(frame.orderRepository.findByCourier(courier));
    }
}
