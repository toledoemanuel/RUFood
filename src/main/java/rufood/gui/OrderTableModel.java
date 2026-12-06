// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import rufood.model.orders.Order;

// modelo para mostrar os pedidos em uma JTable
public class OrderTableModel extends AbstractTableModel {
    private String[] columns = { "Restaurante", "Cliente", "Motoboy", "Total", "Status", "Codigo" };
    private List<Order> orders = new ArrayList<>();
    private boolean showCode;

    // o código de entrega só pode ser mostrado ao cliente
    public OrderTableModel(boolean showCode) {
        this.showCode = showCode;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
        fireTableDataChanged();
    }

    public Order getOrder(int row) {
        if (row < 0 || row >= orders.size()) {
            return null;
        }
        return orders.get(row);
    }

    @Override
    public int getRowCount() {
        return orders.size();
    }

    @Override
    public int getColumnCount() {
        if (showCode) {
            return columns.length;
        }
        return columns.length - 1;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Order order = orders.get(row);
        switch (column) {
            case 0:
                return order.getRestaurant().getName();
            case 1:
                return order.getCustomer().getName();
            case 2:
                if (order.getCourier() == null) {
                    return "-";
                }
                return order.getCourier().getName();
            case 3:
                return "R$ " + order.calculateTotal();
            case 4:
                return order.getStatus();
            case 5:
                return order.getDeliveryCode();
            default:
                return "";
        }
    }
}
