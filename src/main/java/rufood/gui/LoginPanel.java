// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import rufood.model.users.User;

public class LoginPanel extends JPanel {

    public LoginPanel(MainFrame frame) {
        setLayout(new GridLayout(4, 2, 10, 10));

        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginButton = new JButton("Entrar");
        JButton registerButton = new JButton("Criar conta");

        add(new JLabel("Bem vindo ao RUFood!"));
        add(new JLabel(""));
        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Senha:"));
        add(passwordField);
        add(loginButton);
        add(registerButton);

        loginButton.addActionListener(e -> {
            try {
                String password = new String(passwordField.getPassword());
                User user = frame.authService.login(emailField.getText(), password);
                frame.openUserScreen(user);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        registerButton.addActionListener(e -> frame.showRegister());
    }
}
