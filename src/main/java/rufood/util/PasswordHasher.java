// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordHasher
{
    // Construtor privado, pois seus único métodos é estático, então não faz sentido criar objetos dela
    private PasswordHasher() { }

    public static String hash(String password)
    {
        if (password == null)
            throw new IllegalArgumentException("A senha não pode ser nula.");

        try
        {
            // Pede para que o Java implemente o algoritmo SHA-256, que transforma uma entrada em um resultado de 32 bytes
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Conversão da senha para bytes. UTF-8 para funcionar em qualquer computador
            byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);

            // Calcula o hash.
            byte[] hashBytes = digest.digest(passwordBytes);

            // Converte para hexadecimal, para que possa ser guardado no JSON
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes)
            {
                // Formatação: %x = hexadecimal, 02 = sempre 2 caracteres, ex: 5 -> 05 evitando que bytes diferentes gerem o mesmo texto
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        }
        catch (NoSuchAlgorithmException e)
        {
            // Todo Java tem o SHA-256, porém o tratamento é obrigatório. Para evitá-lo, usamos uma exceção unchecked. 
            throw new IllegalStateException("Algoritmo SHA-256 indisponível", e);
        }
    }
}