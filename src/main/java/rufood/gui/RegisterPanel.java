// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.GridLayout;
import java.math.BigDecimal;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import rufood.model.users.Address;
import rufood.model.users.Courier;
import rufood.model.users.Customer;
import rufood.model.users.Restaurant;
import rufood.model.users.User;

// tela de cadastro: preenche os dados basicos e depois pergunta o resto com caixinhas
public class RegisterPanel extends JPanel {

    public RegisterPanel(MainFrame frame) {
        setLayout(new GridLayout(7, 2, 10, 10));

        String[] types = { "Cliente", "Restaurante", "Motoboy" };
        JComboBox<String> typeCombo = new JComboBox<>(types);
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField phoneField = new JTextField();
        JButton registerButton = new JButton("Cadastrar");
        JButton backButton = new JButton("Voltar");

        add(new JLabel("Tipo de conta:"));
        add(typeCombo);
        add(new JLabel("Nome:"));
        add(nameField);
        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Senha:"));
        add(passwordField);
        add(new JLabel("Telefone:"));
        add(phoneField);
        add(new JLabel("(o resto dos dados sera perguntado depois)"));
        add(new JLabel(""));
        add(registerButton);
        add(backButton);

        backButton.addActionListener(e -> frame.showLogin());

        registerButton.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());
            String phone = phoneField.getText();
            String type = (String) typeCombo.getSelectedItem();

            try {
                User newUser;
                if (type.equals("Cliente")) {
                    String cpf = JOptionPane.showInputDialog(this, "CPF:");
                    Address address = askAddress();
                    newUser = new Customer(name, email, password, phone, cpf, address);
                } else if (type.equals("Restaurante")) {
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
        });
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
