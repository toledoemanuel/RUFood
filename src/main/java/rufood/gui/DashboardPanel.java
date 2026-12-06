// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import rufood.model.users.User;

// parte em comum das telas de cliente, restaurante e motoboy (o topo com o nome e o botao de sair)
public abstract class DashboardPanel extends JPanel {
    protected MainFrame frame;
    protected JLabel infoLabel = new JLabel();

    public DashboardPanel(MainFrame frame, User user) {
        this.frame = frame;
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ola, " + user.getName() + "!   "));
        top.add(infoLabel);
        JButton logoutButton = new JButton("Sair");
        top.add(logoutButton);
        add(top, BorderLayout.NORTH);

        logoutButton.addActionListener(e -> {
            frame.authService.logout();
            frame.showLogin();
        });
    }

    // cada tela atualiza do seu jeito
    public abstract void refresh();
}
