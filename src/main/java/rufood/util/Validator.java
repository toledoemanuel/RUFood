// Autor: Emanuel Nunes Gonçalves Toledo e João Vitor Xavier Lima Silva
// Matrícula: 202535022 e 202535025

package rufood.util;

import java.math.BigDecimal;

import rufood.exception.ValidationException;

public final class Validator 
{
    private static final int[] CNPJ_WEIGHTS_FIRST = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] CNPJ_WEIGHTS_SECOND = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    // construtor privado, já que a classe é final
    private Validator() { }

    public static boolean isValidCpf(String cpf)
    {
        // pode ser inserido com ou sem pontuação
        if (cpf == null || !cpf.matches("\\d{3}\\.?\\d{3}\\.?\\d{3}\\-?\\d{2}"))
            return false;

        // remove '.' e '-' caso cpf seja inserido dessa forma
        String digits = cpf.replaceAll("\\D", "");

        if (allDigitsEquals(digits))
            return false;

        int first = cpfCheckDigits(digits, 9);
        int second = cpfCheckDigits(digits, 10);

        // verifica se os ultimos 2 valores estão de acordo com a lógica
        return digits.charAt(9) - '0' == first && digits.charAt(10) - '0' == second;
    }

    private static boolean allDigitsEquals(String digits)
    {
        // .chars() transforma cada caractere em dígito, o .distinc() remove os repetidos, o .count() conta a quantidade caso tenha sobrado apenas 1, todos eram iguais, ou seja, cpf inválido
        return digits.chars().distinct().count() == 1;
    }

    private static int cpfCheckDigits(String digits, int length)
    {
        int sum = 0;

        for (int i = 0; i < length; i++)
        {
            // lógica de validação do cpf: os últimos 2 dígitos do cpf são baseados nos anteriores: são o resto da divisão da soma ponderada (com peso decrescente) deles por 11.
            // o digits.charAt(i) - '0' transforma o caracter em valor numérico
            sum += (digits.charAt(i) - '0') * (length + 1 - i);
        }

        int remainder = sum % 11;

        if (remainder < 2)
            return 0;
        
        return 11 - remainder;
    }

    public static boolean isValidCnpj(String cnpj)
    {
        // pode ser inserido com ou sem pontuação
        if (cnpj == null || !cnpj.matches("\\d{2}\\.?\\d{3}\\.?\\d{3}/?\\d{4}-?\\d{2}"))
            return false;

        
        // remove '\' caso cnpj seja inserido dessa forma
        String digits = cnpj.replaceAll("\\D", "");

        if (allDigitsEquals(digits))
            return false;

        int first = cnpjCheckDigits(digits, CNPJ_WEIGHTS_FIRST);
        int second = cnpjCheckDigits(digits, CNPJ_WEIGHTS_SECOND);

        // verifica se os 2 últimos valores estão de acordo com a lógica
        return digits.charAt(12) - '0' == first && digits.charAt(13) - '0' == second;
    }

    private static int cnpjCheckDigits(String digits, int [] weights)
    {
        int sum = 0;

        for (int i = 0; i < weights.length; i++)
        {
            // mesma lógica do cpf: os últimos 2 dígitos do cnpj são baseados nos anteriores: são o resto da divisão da soma ponderada (com os pesos já pré-estabelecidos) deles por 11.
            sum += (digits.charAt(i) - '0') * weights[i];
        }

        int remainder = sum % 11;

        if (remainder < 2)
            return 0;

        return 11 - remainder;
    }

    public static void validateName(String name) throws ValidationException {
        if (name == null || name.trim().length() < 2)
            throw new ValidationException("O nome deve ter pelo menos 2 caracteres.");
    }

    public static void validatePhone(String phone) throws ValidationException
    {
        if (phone == null || phone.trim().isBlank() || phone.isEmpty())
            throw new ValidationException("O campo de telefone é obrigatório.");

        // remove parênteses, hífens e espaços
        String cleanPhone = phone.replaceAll("[\\s()-]", "");

        // verifica se tem apenas números
        if (!cleanPhone.matches("\\d+"))
            throw new ValidationException("Apenas são permitidos números no telefone.");

        if (cleanPhone.length() < 9)
            throw new ValidationException("O telefone deve ter pelo menos 9 dígitos.");
    }

    public static void validatePositive(double value, String field) throws ValidationException {
        // verifica caso uma eventual entrada do usuário em um determinado campo numérico não seja positiva
        // o formato !(value > 0) também verifica NaN.
        if (!(value > 0))
            throw new ValidationException("O campo " + field + " deve ser maior que 0.");
    }

    // validação para BigDecimal (sobrecarga)
    public static void validatePositive(BigDecimal value, String field) throws ValidationException
    {
        if (value == null || value.signum() <= 0)
            throw new ValidationException("O campo " + field + " deve ser maior que 0.");
    }

    public static void validateRequired(String value, String field) throws ValidationException {
        // verifica caso uma eventual entrada do usuário em um determinado campo de texto esteja vazio.
        if (value == null || value.isBlank())
            throw new ValidationException("O campo " + field + " é obrigatório.");
    }

}
