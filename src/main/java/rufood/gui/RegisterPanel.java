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

    // objetos vazios usados só para validar cada campo com os setters do modelo
    private Customer customerChecker = new Customer();
    private Restaurant restaurantChecker = new Restaurant();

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
            String name = askName();
            String email = askEmail();
            String password = askNewPassword();
            String phone = askPhone();
            String cpf = askCpf();
            Address address = askAddress();

            Customer customer = new Customer(name, email, password, phone, cpf, address);
            finishRegister(customer);
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void registerRestaurant() {
        try {
            String name = askName();
            String email = askEmail();
            String password = askNewPassword();
            String phone = askPhone();
            String cnpj = askCnpj();
            String foodType = Dialogs.askRequiredText(this, "Tipo de comida (ex: pizza, japonesa):");
            String hours = Dialogs.askRequiredText(this, "Horario de funcionamento (ex: 18h as 23h):");
            int maxOrders = Dialogs.askPositiveInt(this, "Maximo de pedidos ao mesmo tempo:");
            Address address = askAddress();

            Restaurant restaurant = new Restaurant(name, email, password, phone, cnpj, foodType, hours, maxOrders, address);
            finishRegister(restaurant);
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    private void registerCourier() {
        try {
            String name = askName();
            String email = askEmail();
            String password = askNewPassword();
            String phone = askPhone();
            String cpf = askCpf();
            BigDecimal minFee = Dialogs.askPositiveMoney(this, "Frete minimo que voce aceita (R$):");
            int maxVolume = Dialogs.askPositiveInt(this, "Volume maximo que voce carrega:");

            Courier courier = new Courier(name, email, password, phone, cpf, minFee, maxVolume);
            finishRegister(courier);
        } catch (Exception ex) {
            Dialogs.showError(this, ex);
        }
    }

    // igual para os três tipos: salva o usuário e volta para a tela de login
    private void finishRegister(User user) throws Exception {
        frame.authService.register(user);
        Dialogs.message(this, "Conta criada! Agora faca o login.");
        frame.showLogin();
    }

    // ---------- campos ----------
    // cada método continua perguntando até o valor ser válido (ou o usuário cancelar)
    // para validar o valor usamos os setters do modelo, assim as regras são as mesmas do modelo

    private String askName() throws CancelledException {
        while (true) {
            String name = Dialogs.askText(this, "Nome:");
            try {
                customerChecker.setName(name);
                return name;
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    private String askEmail() throws CancelledException {
        while (true) {
            String email = Dialogs.askText(this, "Email:");
            try {
                customerChecker.setEmail(email);
                if (frame.userRepository.findByEmail(email.trim()) == null) {
                    return email.trim();
                }
                Dialogs.message(this, "Ja existe uma conta com esse email.");
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    private String askNewPassword() throws CancelledException {
        while (true) {
            String password = Dialogs.askPassword(this);
            try {
                customerChecker.changePassword(password);
                return password;
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    private String askPhone() throws CancelledException {
        while (true) {
            String phone = Dialogs.askText(this, "Telefone:");
            try {
                customerChecker.setPhone(phone);
                return phone;
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    private String askCpf() throws CancelledException {
        while (true) {
            String cpf = Dialogs.askText(this, "CPF:");
            try {
                customerChecker.setCpf(cpf);
                return cpf;
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    private String askCnpj() throws CancelledException {
        while (true) {
            String cnpj = Dialogs.askText(this, "CNPJ:");
            try {
                restaurantChecker.setCnpj(cnpj);
                return cnpj;
            } catch (ValidationException ex) {
                Dialogs.message(this, ex.getMessage());
            }
        }
    }

    private Address askAddress() throws CancelledException, ValidationException {
        String street = Dialogs.askRequiredText(this, "Rua:");
        String number = Dialogs.askRequiredText(this, "Numero:");
        String district = Dialogs.askRequiredText(this, "Bairro:");
        int x = Dialogs.askInt(this, "Coordenada X do endereco:");
        int y = Dialogs.askInt(this, "Coordenada Y do endereco:");
        return new Address(street, number, district, x, y);
    }
}
