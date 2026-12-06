// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import rufood.exception.AuthenticationException;
import rufood.model.users.User;

// primeira tela: só botões, os dados são pedidos em diálogos
// implementa ActionListener: a própria classe trata os cliques dos botões em actionPerformed
public class LoginPanel extends JPanel implements ActionListener {
    private MainFrame frame;
    private JButton loginButton = new JButton("Entrar");
    private JButton registerButton = new JButton("Criar conta");
    private JButton closeButton = new JButton("Fechar programa");

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridLayout(4, 1, 10, 10));

        add(new JLabel("Bem vindo ao RUFood!", SwingConstants.CENTER));
        add(loginButton);
        add(registerButton);
        add(closeButton);

        // "this" significa que este painel será avisado quando os botões forem clicados
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        closeButton.addActionListener(this);
    }

    // chamado quando qualquer um dos botões é clicado, getSource() diz qual foi
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            login();
        } else if (e.getSource() == registerButton) {
            frame.showRegister();
        } else if (e.getSource() == closeButton) {
            System.exit(0);
        }
    }

    // continua pedindo email e senha até o login dar certo ou o usuário cancelar
    private void login() {
        try {
            String email = "";
            while (true) {
                email = Dialogs.askText(this, "Email:", email); // mostra o último email digitado
                String password = Dialogs.askPassword(this);
                try {
                    User user = frame.authService.login(email, password);
                    frame.openUserScreen(user);
                    return;
                } catch (AuthenticationException ex) {
                    Dialogs.message(this, ex.getMessage());
                }
            }
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }
}
