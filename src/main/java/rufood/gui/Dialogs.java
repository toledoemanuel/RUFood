// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.Component;
import java.math.BigDecimal;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

import rufood.exception.ValidationException;
import rufood.model.users.Address;
import rufood.model.users.FoodType;

// todos os diálogos (JOptionPane) usados pelas telas ficam aqui, para as telas não repetirem esse código
// regras dos métodos "ask":
//  - se o usuário digitar algo inválido, o erro é mostrado e a mesma pergunta é feita de novo
//  - se o usuário clicar em cancelar, uma CancelledException é lançada e a ação inteira é interrompida
public class Dialogs {

    public static void message(Component parent, String text) {
        JOptionPane.showMessageDialog(parent, text);
    }

    // usado no catch de todas as ações das telas
    public static void showError(Component parent, Exception ex) {
        // quando o usuário cancela, a ação só é interrompida, não há erro para mostrar
        if (ex instanceof CancelledException) {
            return;
        }
        message(parent, ex.getMessage());
    }

    // sim = true, não ou fechar o diálogo = false
    public static boolean confirm(Component parent, String question, String title) {
        int answer = JOptionPane.showConfirmDialog(parent, question, title, JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    // ---------- texto ----------

    // texto que pode ser vazio
    public static String askText(Component parent, String question) throws CancelledException {
        return askText(parent, question, "");
    }

    public static String askText(Component parent, String question, String initialValue) throws CancelledException {
        String answer = JOptionPane.showInputDialog(parent, question, initialValue);
        if (answer == null) {
            throw new CancelledException();
        }
        return answer;
    }

    // texto que não pode ser vazio
    public static String askRequiredText(Component parent, String question) throws CancelledException {
        while (true) {
            String answer = askText(parent, question);
            if (!answer.isBlank()) {
                return answer.trim();
            }
            message(parent, "Esse campo e obrigatorio.");
        }
    }

    public static String askPassword(Component parent) throws CancelledException {
        return askPassword(parent, "Senha");
    }

    // o título aparece no topo do diálogo (ex: "Senha atual", "Nova senha")
    public static String askPassword(Component parent, String title) throws CancelledException {
        JPasswordField passwordField = new JPasswordField();
        int answer = JOptionPane.showConfirmDialog(parent, passwordField, title, JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            throw new CancelledException();
        }
        return new String(passwordField.getPassword());
    }

    // ---------- números inteiros ----------

    public static int askInt(Component parent, String question) throws CancelledException {
        return askInt(parent, question, "");
    }

    public static int askInt(Component parent, String question, String initialValue) throws CancelledException {
        while (true) {
            String answer = askText(parent, question, initialValue);
            try {
                return Integer.parseInt(answer.trim());
            } catch (NumberFormatException e) {
                message(parent, "Digite um numero inteiro valido.");
            }
        }
    }

    public static int askPositiveInt(Component parent, String question) throws CancelledException {
        return askPositiveInt(parent, question, "");
    }

    public static int askPositiveInt(Component parent, String question, String initialValue) throws CancelledException {
        while (true) {
            int number = askInt(parent, question, initialValue);
            if (number > 0) {
                return number;
            }
            message(parent, "O numero deve ser maior que zero.");
        }
    }

    public static int askIntBetween(Component parent, String question, int min, int max) throws CancelledException {
        while (true) {
            int number = askInt(parent, question);
            if (number >= min && number <= max) {
                return number;
            }
            message(parent, "Digite um numero de " + min + " a " + max + ".");
        }
    }

    // ---------- dinheiro ----------

    // valor que pode ser zero, mas não negativo
    public static BigDecimal askMoney(Component parent, String question) throws CancelledException {
        while (true) {
            String answer = askText(parent, question);
            try {
                BigDecimal value = new BigDecimal(answer.trim().replace(",", "."));
                if (value.compareTo(BigDecimal.ZERO) >= 0) {
                    return value;
                }
                message(parent, "O valor nao pode ser negativo.");
            } catch (NumberFormatException e) {
                message(parent, "Digite um valor valido (ex: 12,50).");
            }
        }
    }

    public static BigDecimal askPositiveMoney(Component parent, String question) throws CancelledException {
        while (true) {
            BigDecimal value = askMoney(parent, question);
            if (value.compareTo(BigDecimal.ZERO) > 0) {
                return value;
            }
            message(parent, "O valor deve ser maior que zero.");
        }
    }

    // ---------- endereço ----------

    public static Address askAddress(Component parent) throws CancelledException, ValidationException {
        String street = askRequiredText(parent, "Rua:");
        String number = askRequiredText(parent, "Numero:");
        String district = askRequiredText(parent, "Bairro:");
        int x = askInt(parent, "Coordenada X do endereco:");
        int y = askInt(parent, "Coordenada Y do endereco:");
        return new Address(street, number, district, x, y);
    }

    // ---------- listas ----------

    // mostra uma lista de opções e retorna a posição da escolhida
    public static int choose(Component parent, String question, String title, String[] options) throws CancelledException {
        String chosen = (String) JOptionPane.showInputDialog(parent, question, title,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (chosen == null) {
            throw new CancelledException();
        }
        int position = 0;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(chosen)) {
                position = i;
            }
        }
        return position;
    }

    // mostra a lista de tipos de comida e retorna o escolhido
    public static FoodType chooseFoodType(Component parent, String question) throws CancelledException {
        FoodType[] types = FoodType.values();
        String[] options = new String[types.length];
        for (int i = 0; i < types.length; i++) {
            options[i] = types[i].getDisplayName();
        }
        return types[choose(parent, question, "Tipo de comida", options)];
    }

    // diálogo com um botão para cada opção, retorna a posição do botão clicado
    public static int chooseButton(Component parent, String question, String title, String[] options) throws CancelledException {
        int chosen = JOptionPane.showOptionDialog(parent, question, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (chosen == JOptionPane.CLOSED_OPTION) {
            throw new CancelledException();
        }
        return chosen;
    }
}
