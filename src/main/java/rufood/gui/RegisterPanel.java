// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import rufood.exception.ValidationException;
import rufood.model.users.Address;
import rufood.model.users.Courier;
import rufood.model.users.Customer;
import rufood.model.users.Restaurant;
import rufood.model.users.User;

// tela de cadastro: um botão para cada tipo de conta, depois os dados são pedidos em diálogos
public class RegisterPanel extends JPanel implements ActionListener {
    private MainFrame frame;
    private JButton customerButton = new JButton("Sou cliente");
    private JButton restaurantButton = new JButton("Sou restaurante");
    private JButton courierButton = new JButton("Sou motoboy");
    private JButton backButton = new JButton("Voltar");

    public RegisterPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridLayout(5, 1, 10, 10));

        add(new JLabel("Que tipo de conta voce quer criar?", SwingConstants.CENTER));
        add(customerButton);
        add(restaurantButton);
        add(courierButton);
        add(backButton);

        customerButton.addActionListener(this);
        restaurantButton.addActionListener(this);
        courierButton.addActionListener(this);
        backButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == customerButton) {
            registerCustomer();
        } else if (e.getSource() == restaurantButton) {
            registerRestaurant();
        } else if (e.getSource() == courierButton) {
            registerCourier();
        } else if (e.getSource() == backButton) {
            frame.showLogin();
        }
    }

    private void registerCustomer() {
        try {
            String name = Dialogs.askText(this, "Nome:");
            String email = Dialogs.askText(this, "Email:");
            String password = Dialogs.askPassword(this);
            String phone = Dialogs.askText(this, "Telefone:");
            String cpf = Dialogs.askText(this, "CPF:");
            Address address = askAddress();

            Customer customer = new Customer(name, email, password, phone, cpf, address);
            finishRegister(customer);
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }

    private void registerRestaurant() {
        try {
            String name = Dialogs.askText(this, "Nome:");
            String email = Dialogs.askText(this, "Email:");
            String password = Dialogs.askPassword(this);
            String phone = Dialogs.askText(this, "Telefone:");
            String cnpj = Dialogs.askText(this, "CNPJ:");
            String foodType = Dialogs.askText(this, "Tipo de comida (ex: pizza, japonesa):");
            String hours = Dialogs.askText(this, "Horario de funcionamento (ex: 18h as 23h):");
            int maxOrders = Dialogs.askInt(this, "Maximo de pedidos ao mesmo tempo:");
            Address address = askAddress();

            Restaurant restaurant = new Restaurant(name, email, password, phone, cnpj, foodType, hours, maxOrders, address);
            finishRegister(restaurant);
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }

    private void registerCourier() {
        try {
            String name = Dialogs.askText(this, "Nome:");
            String email = Dialogs.askText(this, "Email:");
            String password = Dialogs.askPassword(this);
            String phone = Dialogs.askText(this, "Telefone:");
            String cpf = Dialogs.askText(this, "CPF:");
            BigDecimal minFee = Dialogs.askMoney(this, "Frete minimo que voce aceita (R$):");
            int maxVolume = Dialogs.askInt(this, "Volume maximo que voce carrega:");

            Courier courier = new Courier(name, email, password, phone, cpf, minFee, maxVolume);
            finishRegister(courier);
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }

    // igual para os três tipos: salva o usuário e volta para a tela de login
    private void finishRegister(User user) throws Exception {
        frame.authService.register(user);
        Dialogs.message(this, "Conta criada! Agora faca o login.");
        frame.showLogin();
    }

    private Address askAddress() throws ValidationException {
        String street = Dialogs.askText(this, "Rua:");
        String number = Dialogs.askText(this, "Numero:");
        String district = Dialogs.askText(this, "Bairro:");
        int x = Dialogs.askInt(this, "Coordenada X do endereco:");
        int y = Dialogs.askInt(this, "Coordenada Y do endereco:");
        return new Address(street, number, district, x, y);
    }
}
