// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import rufood.model.users.User;

// primeira tela: só botões, os dados são pedidos em diálogos
public class LoginPanel extends JPanel {
    private MainFrame frame;

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridLayout(4, 1, 10, 10));

        JButton loginButton = new JButton("Entrar");
        JButton registerButton = new JButton("Criar conta");
        JButton closeButton = new JButton("Fechar programa");

        add(new JLabel("Bem vindo ao RUFood!", SwingConstants.CENTER));
        add(loginButton);
        add(registerButton);
        add(closeButton);

        // "e -> login()" significa: quando o botão é clicado, chama login()
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> frame.showRegister());
        closeButton.addActionListener(e -> System.exit(0));
    }

    private void login() {
        try {
            String email = Dialogs.askText(this, "Email:");
            String password = Dialogs.askPassword(this);
            User user = frame.authService.login(email, password);
            frame.openUserScreen(user);
        } catch (Exception ex) {
            Dialogs.message(this, ex.getMessage());
        }
    }
}
