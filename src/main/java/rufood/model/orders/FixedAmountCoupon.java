// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.model.orders;

import rufood.exception.ValidationException;
import rufood.util.Validator;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FixedAmountCoupon extends Coupon{
    private static final long serialVersionUID = 1L;

    private BigDecimal discountAmount;

    public FixedAmountCoupon(String code, BigDecimal minOrderValue, boolean active, BigDecimal discountAmount, LocalDate expirationDate) throws ValidationException {
        super(code, minOrderValue, active, expirationDate);
        setDiscountAmount(discountAmount);
    }

    public BigDecimal getDiscountAmount(){
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) throws ValidationException{
        Validator.validatePositive(discountAmount, "valor do desconto");
        this.discountAmount = discountAmount;
    }

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal) {
        if (!isApplicable(subtotal)) {
            return BigDecimal.ZERO;
        }
        // retorna o menor valor entre o desconto e o subtotal, evitando que o total do pedido fique negativo
        return discountAmount.min(subtotal);
    }
}
