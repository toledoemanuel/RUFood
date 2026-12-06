// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

import rufood.model.users.User;

// primeira tela: só botões, os dados são pedidos em diálogos
public class LoginPanel extends JPanel {

    public LoginPanel(MainFrame frame) {
        setLayout(new GridLayout(4, 1, 10, 10));

        JButton loginButton = new JButton("Entrar");
        JButton registerButton = new JButton("Criar conta");
        JButton closeButton = new JButton("Fechar programa");

        add(new JLabel("Bem vindo ao RUFood!", SwingConstants.CENTER));
        add(loginButton);
        add(registerButton);
        add(closeButton);

        loginButton.addActionListener(e -> {
            String email = JOptionPane.showInputDialog(this, "Email:");
            if (email == null) return;

            // caixinha com campo de senha pra nao aparecer o que a pessoa digita
            JPasswordField passwordField = new JPasswordField();
            int ok = JOptionPane.showConfirmDialog(this, passwordField, "Senha", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;

            try {
                User user = frame.authService.login(email, new String(passwordField.getPassword()));
                frame.openUserScreen(user);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        registerButton.addActionListener(e -> frame.showRegister());
        closeButton.addActionListener(e -> System.exit(0));
    }
}
