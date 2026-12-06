// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.model.orders;

import rufood.exception.ValidationException;
import rufood.model.menus.MenuItem;
import rufood.util.Validator;

import java.io.Serializable;
import java.math.BigDecimal;

public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final MenuItem menuItem;

    private int quantity;
    private final BigDecimal unitPrice;

    public OrderItem(MenuItem item, int quantity) throws ValidationException {
        if (item == null)
            throw new ValidationException("Item inválido.");
        menuItem = item;
        setQuantity(quantity);
        unitPrice = item.getPrice();
    }

    public void setQuantity(int q) throws ValidationException {
        Validator.validatePositive(q, "quantidade de itens");
        this.quantity = q;
    }

    public int getQuantity() {
        return quantity;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(new BigDecimal(quantity));
    }
}
