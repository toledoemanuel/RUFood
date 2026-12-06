// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import rufood.exception.RUFoodException;
import rufood.model.users.Customer;
import rufood.model.users.Restaurant;
import rufood.model.users.User;
import rufood.persistence.OrderRepository;
import rufood.persistence.UserRepository;
import rufood.service.AuthService;
import rufood.service.DeliveryService;
import rufood.service.OrderService;
import rufood.service.RestaurantService;

// janela principal, troca o painel que está sendo mostrado (login, cadastro ou a tela do usuário)
public class MainFrame extends JFrame {

    // os repositórios e serviços ficam aqui para todas as telas poderem usá-los
    public UserRepository userRepository = new UserRepository();
    public OrderRepository orderRepository = new OrderRepository();
    public AuthService authService;
    public OrderService orderService;
    public RestaurantService restaurantService;
    public DeliveryService deliveryService;

    public MainFrame() throws RUFoodException {
        super("RUFood");

        // carrega os dados salvos (os dois repositórios ficam no mesmo arquivo)
        try {
            userRepository.load();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Nao foi possivel carregar os dados: " + e.getMessage());
        }

        authService = new AuthService(userRepository);
        orderService = new OrderService(orderRepository);
        restaurantService = new RestaurantService(userRepository, orderRepository);
        deliveryService = new DeliveryService(orderRepository, userRepository);

        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        showLogin();
    }

    public void showScreen(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }

    public void showLogin() {
        showScreen(new LoginPanel(this));
    }

    public void showRegister() {
        showScreen(new RegisterPanel(this));
    }

    // abre a tela certa de acordo com o tipo de usuário
    public void openUserScreen(User user) {
        if (user instanceof Customer) {
            showScreen(new CustomerDashboard(this, (Customer) user));
            return;
        }
        if (user instanceof Restaurant) {
            showScreen(new RestaurantDashboard(this, (Restaurant) user));
            return;
        }
        // TODO: abrir a tela de cada tipo de usuario
        JOptionPane.showMessageDialog(this, "Login feito! Tela de " + user.getName() + " ainda em construcao.");
    }

    // salva tudo no arquivo
    public void save() {
        try {
            userRepository.persist();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao abrir o programa: " + e.getMessage());
        }
    }
}
