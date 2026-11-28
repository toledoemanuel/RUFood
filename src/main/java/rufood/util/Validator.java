// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025

package rufood.util;

public final class Validator 
{
    // construtor privado, já que a classe é final
    private Validator() { }

    public static boolean isValidCpf(String cpf)
    {
        // pode ser inserido no formato 12345678912 ou 123-456-789-12
        if (cpf == null || !cpf.matches("\\d{3}\\.?\\d{3}\\.?\\d{3}\\-?\\d{2}"))
            return false;

        // remove '.' e '-' caso cpf seja inserido dessa forma
        String digits = cpf.replaceAll("\\D", "");

        if (allDigitsEquals(digits))
            return false;

        int first = cpfCheckDigits(digits, 9);
        int second = cpfCheckDigits(digits, 10);

        // verifica se os ultimos 2 valores estão de acordo com a lógica
        return digits.charAt(10) - '0' == first && digits.charAt(11) - '0' == second;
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
}
