// Autor: João Vitor Xavier Lima Silva
// Matrícula: 202535025
package rufood.exception;

public class RUFoodException extends RuntimeException{
    public RUFoodException(String message){
        super(message);
    }
    public RUFoodException(String message, Throwable cause){
        super(message, cause);
    }
}
