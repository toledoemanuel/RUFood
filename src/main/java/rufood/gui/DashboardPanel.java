// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import rufood.exception.ValidationException;
import rufood.model.orders.Order;
import rufood.model.users.User;

// parte comum das telas de cliente, restaurante e motoboy (todas estendem esta classe)
// o nome e o botão de sair ficam no topo, os botões de cada tela ficam no meio
public abstract class DashboardPanel extends JPanel {
    protected MainFrame frame;
    protected JLabel infoLabel = new JLabel();
    private JPanel buttonsPanel = new JPanel(new GridLayout(0, 2, 10, 10));

    public DashboardPanel(MainFrame frame, User user) {
        this.frame = frame;
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton logoutButton = new JButton("Sair");
        top.add(new JLabel("Ola, " + user.getName() + "!   "));
        top.add(infoLabel);
        top.add(logoutButton);

        add(top, BorderLayout.NORTH);
        add(buttonsPanel, BorderLayout.CENTER);

        logoutButton.addActionListener(e -> logout());
    }

    // cada tela atualiza o texto do topo do seu jeito (polimorfismo)
    public abstract void refresh();

    private void logout() {
        frame.authService.logout();
        frame.showLogin();
    }

    protected JButton addButton(String text, ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        buttonsPanel.add(button);
        return button;
    }

    // mostra os pedidos em uma tabela dentro de um diálogo
    protected void showOrders(List<Order> orders, boolean showCode) {
        if (orders.isEmpty()) {
            Dialogs.message(this, "Nenhum pedido.");
            return;
        }
        OrderTableModel model = new OrderTableModel(showCode);
        model.setOrders(orders);

        JScrollPane scroll = new JScrollPane(new JTable(model));
        scroll.setPreferredSize(new Dimension(650, 250));
        JOptionPane.showMessageDialog(this, scroll, "Pedidos", JOptionPane.PLAIN_MESSAGE);
    }

    // abre um diálogo para o usuário escolher um pedido da lista
    protected Order chooseOrder(List<Order> orders, String question) throws ValidationException {
        if (orders.isEmpty()) {
            throw new ValidationException("Nenhum pedido pra escolher.");
        }
        String[] options = new String[orders.size()];
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            options[i] = (i + 1) + ") " + o.getRestaurant().getName() + " / " + o.getCustomer().getName()
                    + " - " + o.getStatus() + " - R$ " + o.calculateTotal();
        }
        int position = Dialogs.choose(this, question, "Escolha o pedido", options);
        return orders.get(position);
    }
}
