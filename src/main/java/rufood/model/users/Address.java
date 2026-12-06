// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

import java.io.Serializable;

import rufood.exception.ValidationException;
import rufood.util.Validator;

public class Address implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String street;
    private String number;
    private String district;
    private int x;
    private int y;

    public Address(){ }

    public Address(String street, String number, String district, int x, int y) throws ValidationException
    {
        setStreet(street);
        setNumber(number);
        setDistrict(district);
        setX(x);
        setY(y);
    }

    public static void validateRequired(Address address) throws ValidationException
    {
        if (address == null)
            throw new ValidationException("O endereço é obrigatório.");

        Validator.validateRequired(address.street, "rua");
        Validator.validateRequired(address.number, "número");
        Validator.validateRequired(address.district, "distrito");
    }

    public String getStreet() { return street; }

    public void setStreet(String street) throws ValidationException
    {
        Validator.validateRequired(street, "rua"); 
        this.street = street.trim(); 
    }

    public String getNumber() { return number; }

    public void setNumber(String number) throws ValidationException
    {
        Validator.validateRequired(number, "número");
        this.number = number.trim(); 
    }

    public String getDistrict() { return district; }

    public void setDistrict(String district) throws ValidationException 
    {
        Validator.validateRequired(district, "distrito");
        this.district = district.trim(); 
    }

    public int getX() { return x; }
    
    public void setX(int x)
    {
        this.x = x; 
    }

    public int getY() { return y; }

    public void setY(int y)
    {
        this.y = y; 
    }

    public int distanceTo (Address other)
    {
        int distance = Math.abs(other.x - this.x) + Math.abs(other.y - this.y);

        return distance;
    }
    
    @Override 
    public String toString()
    {
        return street + ", " + number + " - " + district;
    }
}
