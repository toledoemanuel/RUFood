// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.GridLayout;
import java.math.BigDecimal;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

import rufood.model.users.Address;
import rufood.model.users.Courier;
import rufood.model.users.Customer;
import rufood.model.users.Restaurant;
import rufood.model.users.User;

// tela de cadastro: um botão para cada tipo de conta, depois os dados são pedidos em diálogos
public class RegisterPanel extends JPanel {
    private MainFrame frame;

    public RegisterPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridLayout(5, 1, 10, 10));

        JButton customerButton = new JButton("Sou cliente");
        JButton restaurantButton = new JButton("Sou restaurante");
        JButton courierButton = new JButton("Sou motoboy");
        JButton backButton = new JButton("Voltar");

        add(new JLabel("Que tipo de conta voce quer criar?", SwingConstants.CENTER));
        add(customerButton);
        add(restaurantButton);
        add(courierButton);
        add(backButton);

        customerButton.addActionListener(e -> register("customer"));
        restaurantButton.addActionListener(e -> register("restaurant"));
        courierButton.addActionListener(e -> register("courier"));
        backButton.addActionListener(e -> frame.showLogin());
    }

    private void register(String type) {
        try {
            String name = JOptionPane.showInputDialog(this, "Nome:");
            String email = JOptionPane.showInputDialog(this, "Email:");
            String password = askPassword();
            String phone = JOptionPane.showInputDialog(this, "Telefone:");

            User newUser;
            if (type.equals("customer")) {
                String cpf = JOptionPane.showInputDialog(this, "CPF:");
                Address address = askAddress();
                newUser = new Customer(name, email, password, phone, cpf, address);
            } else if (type.equals("restaurant")) {
                String cnpj = JOptionPane.showInputDialog(this, "CNPJ:");
                String foodType = JOptionPane.showInputDialog(this, "Tipo de comida (ex: pizza, japonesa):");
                String hours = JOptionPane.showInputDialog(this, "Horario de funcionamento (ex: 18h as 23h):");
                int maxOrders = Integer.parseInt(JOptionPane.showInputDialog(this, "Maximo de pedidos ao mesmo tempo:"));
                Address address = askAddress();
                newUser = new Restaurant(name, email, password, phone, cnpj, foodType, hours, maxOrders, address);
            } else {
                String cpf = JOptionPane.showInputDialog(this, "CPF:");
                BigDecimal minFee = new BigDecimal(JOptionPane.showInputDialog(this, "Frete minimo que voce aceita (R$):"));
                int maxVolume = Integer.parseInt(JOptionPane.showInputDialog(this, "Volume maximo que voce carrega:"));
                newUser = new Courier(name, email, password, phone, cpf, minFee, maxVolume);
            }

            frame.authService.register(newUser);
            JOptionPane.showMessageDialog(this, "Conta criada! Agora faca o login.");
            frame.showLogin();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite um numero valido.");
        } catch (NullPointerException ex) {
            // acontece quando a pessoa clica em cancelar numa das caixinhas
            JOptionPane.showMessageDialog(this, "Cadastro cancelado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private String askPassword() {
        JPasswordField passwordField = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(this, passwordField, "Senha", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            throw new NullPointerException();
        }
        return new String(passwordField.getPassword());
    }

    private Address askAddress() throws Exception {
        String street = JOptionPane.showInputDialog(this, "Rua:");
        String number = JOptionPane.showInputDialog(this, "Numero:");
        String district = JOptionPane.showInputDialog(this, "Bairro:");
        int x = Integer.parseInt(JOptionPane.showInputDialog(this, "Coordenada X do endereco:"));
        int y = Integer.parseInt(JOptionPane.showInputDialog(this, "Coordenada Y do endereco:"));
        return new Address(street, number, district, x, y);
    }
}
