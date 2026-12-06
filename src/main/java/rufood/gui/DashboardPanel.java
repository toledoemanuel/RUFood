// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import rufood.exception.ValidationException;
import rufood.model.menus.MenuItem;
import rufood.model.menus.MenuSection;
import rufood.model.orders.Order;
import rufood.model.users.Restaurant;
import rufood.model.users.User;

// parte comum das telas de cliente, restaurante e motoboy (todas estendem esta classe)
// o nome e o botão de sair ficam no topo, os botões de cada tela ficam no meio
// implementa ActionListener: esta classe trata os cliques dos botões em actionPerformed
public abstract class DashboardPanel extends JPanel implements ActionListener {
    protected MainFrame frame;
    protected User user;
    protected JLabel infoLabel = new JLabel();
    private JLabel helloLabel = new JLabel();
    // GridLayout com 0 linhas = quantas linhas forem necessárias, sempre 2 colunas
    private JPanel buttonsPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    private JButton logoutButton = new JButton("Sair");
    private JButton editAccountButton = new JButton("Alterar Cadastro");

    public DashboardPanel(MainFrame frame, User user) {
        this.frame = frame;
        this.user = user;
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        helloLabel.setText("Ola, " + user.getName() + "!   ");
        top.add(helloLabel);
        top.add(infoLabel);
        top.add(editAccountButton);
        top.add(logoutButton);

        add(top, BorderLayout.NORTH);
        add(buttonsPanel, BorderLayout.CENTER);

        logoutButton.addActionListener(this);
        editAccountButton.addActionListener(this);
    }

    // cada tela atualiza o texto do topo do seu jeito (polimorfismo)
    public abstract void refresh();

    // cada tela decide o que fazer com os próprios botões (polimorfismo)
    protected abstract void buttonClicked(Object button);

    // chamado quando qualquer botão da tela é clicado, getSource() diz qual foi
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutButton) {
            logout();
        } else if (e.getSource() == editAccountButton) {
            editAccount();
        } else {
            buttonClicked(e.getSource());
        }
    }

    private void logout() {
        frame.authService.logout();
        frame.showLogin();
    }

    // ---------- editar conta ----------

    // primeiro diálogo: uma lista com o que pode ser alterado
    // segundo(s) diálogo(s): pede a nova informação
    private void editAccount() {
        try {
            List<String> options = editOptions();
            options.add("Excluir conta"); // sempre a última opção
            String[] array = options.toArray(new String[0]); // o diálogo precisa de um array
            int position = Dialogs.choose(this, "O que voce quer alterar?", "Alterar Cadastro", array);

            if (options.get(position).equals("Excluir conta")) {
                deleteAccount();
                return;
            }

            editField(options.get(position));

            // updateAccount verifica o email e salva o arquivo
            frame.authService.updateAccount(user);
            helloLabel.setText("Ola, " + user.getName() + "!   ");
            refresh();
            Dialogs.message(this, "Cadastro atualizado!");
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void deleteAccount() throws Exception {
        boolean sure = Dialogs.confirm(this, "Tem certeza que quer excluir a sua conta? Isso nao pode ser desfeito.",
                "Excluir conta");
        if (!sure) {
            return;
        }
        // deleteAccount remove o usuário, salva o arquivo e faz o logout
        frame.authService.deleteAccount(user);
        Dialogs.message(this, "Conta excluida.");
        frame.showLogin();
    }

    // opções que todo usuário tem
    // as telas sobrescrevem este método para adicionar as próprias opções (chamando super primeiro)
    protected List<String> editOptions() {
        List<String> options = new ArrayList<>();
        options.add("Nome");
        options.add("Email");
        options.add("Telefone");
        options.add("Senha");
        return options;
    }

    // altera os campos que todo usuário tem
    // as telas sobrescrevem este método para as próprias opções e chamam super para as outras
    // cada campo continua perguntando até o setter aceitar o valor (ou o usuário cancelar)
    protected void editField(String option) throws Exception {
        if (option.equals("Nome")) {
            while (true) {
                String name = Dialogs.askText(this, "Novo nome:", user.getName());
                try {
                    user.setName(name);
                    return;
                } catch (ValidationException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
        } else if (option.equals("Email")) {
            while (true) {
                String email = Dialogs.askText(this, "Novo email:", user.getEmail()).trim();
                User other = frame.userRepository.findByEmail(email);
                if (other != null && !other.getId().equals(user.getId())) {
                    Dialogs.message(this, "Ja existe uma conta com esse email.");
                } else {
                    try {
                        user.setEmail(email);
                        return;
                    } catch (ValidationException ex) {
                        Dialogs.message(this, ex.getMessage());
                    }
                }
            }
        } else if (option.equals("Telefone")) {
            while (true) {
                String phone = Dialogs.askText(this, "Novo telefone:", user.getPhone());
                try {
                    user.setPhone(phone);
                    return;
                } catch (ValidationException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
        } else if (option.equals("Senha")) {
            changePassword();
        }
    }

    private void changePassword() throws CancelledException {
        // primeiro confirma a senha atual
        while (true) {
            String current = Dialogs.askPassword(this, "Senha atual");
            if (user.authenticate(user.getEmail(), current)) {
                break;
            }
            Dialogs.message(this, "Senha atual incorreta.");
        }
        // depois pede a nova
        while (true) {
            String newPassword = Dialogs.askPassword(this, "Nova senha");
            try {
                user.changePassword(newPassword);
                return;
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    // cria um botão no meio da tela, os cliques vão para actionPerformed
    protected JButton addButton(String text) {
        JButton button = new JButton(text);
        button.addActionListener(this);
        buttonsPanel.add(button);
        return button;
    }

    // texto do cardápio, usado pelas telas de cliente e restaurante
    // os pratos do dia (Menu.getDailySpecials) ganham uma estrela
    protected String menuText(Restaurant restaurant) {
        List<MenuItem> dailySpecials = restaurant.getMenu().getDailySpecials();
        String text = "Cardapio de " + restaurant.getName() + "\n\n";

        for (MenuSection section : restaurant.getMenu().getSections()) {
            text += "== " + section.getName() + " ==\n";
            for (MenuItem item : section.getItems()) {
                if (dailySpecials.contains(item)) {
                    text += "\u2605 "; // estrela
                }
                text += item.getName() + " - R$ " + item.getPrice();
                if (!item.isAvailable()) {
                    text += " (indisponivel)";
                }
                text += "\n";
            }
        }

        if (restaurant.getMenu().getSections().isEmpty()) {
            text += "O cardapio esta vazio.";
        } else {
            text += "\n\u2605 = prato do dia";
        }
        return text;
    }

    // pedidos esperando alguma ação deste usuário
    // getOrdersAwaitingAction é abstrato em User, então cada tipo (cliente, restaurante, motoboy)
    // retorna uma lista diferente (polimorfismo)
    protected void showPendingOrders(boolean showCode) {
        showOrders(user.getOrdersAwaitingAction(frame.orderRepository.findAll()), showCode);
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
    protected Order chooseOrder(List<Order> orders, String question) throws ValidationException, CancelledException {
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
