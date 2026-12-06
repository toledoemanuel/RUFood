// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

import java.awt.Component;
import java.math.BigDecimal;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

import rufood.exception.ValidationException;

// todos os diálogos (JOptionPane) usados pelas telas ficam aqui, para as telas não repetirem esse código
// se o usuário clicar em cancelar ou digitar algo inválido, uma ValidationException é lançada
// e a tela só mostra a mensagem da exceção
public class Dialogs {

    public static void message(Component parent, String text) {
        JOptionPane.showMessageDialog(parent, text);
    }

    public static boolean confirm(Component parent, String question, String title) {
        int answer = JOptionPane.showConfirmDialog(parent, question, title, JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    public static String askText(Component parent, String question) throws ValidationException {
        return askText(parent, question, "");
    }

    public static String askText(Component parent, String question, String initialValue) throws ValidationException {
        String answer = JOptionPane.showInputDialog(parent, question, initialValue);
        if (answer == null) {
            throw new ValidationException("Cancelado.");
        }
        return answer;
    }

    public static int askInt(Component parent, String question) throws ValidationException {
        return askInt(parent, question, "");
    }

    public static int askInt(Component parent, String question, String initialValue) throws ValidationException {
        String answer = askText(parent, question, initialValue);
        try {
            return Integer.parseInt(answer.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Digite um numero valido.");
        }
    }

    public static BigDecimal askMoney(Component parent, String question) throws ValidationException {
        String answer = askText(parent, question);
        try {
            return new BigDecimal(answer.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidationException("Digite um valor valido.");
        }
    }

    // caixinha com campo de senha pra nao aparecer o que a pessoa digita
    public static String askPassword(Component parent) throws ValidationException {
        JPasswordField passwordField = new JPasswordField();
        int answer = JOptionPane.showConfirmDialog(parent, passwordField, "Senha", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            throw new ValidationException("Cancelado.");
        }
        return new String(passwordField.getPassword());
    }

    // mostra uma lista de opções e retorna a posição da escolhida
    public static int choose(Component parent, String question, String title, String[] options) throws ValidationException {
        String chosen = (String) JOptionPane.showInputDialog(parent, question, title,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (chosen == null) {
            throw new ValidationException("Cancelado.");
        }
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(chosen)) {
                return i;
            }
        }
        throw new ValidationException("Opcao invalida.");
    }
}
