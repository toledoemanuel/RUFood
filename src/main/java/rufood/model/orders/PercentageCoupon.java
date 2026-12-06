// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.model.orders;

import rufood.exception.ValidationException;
import rufood.util.Validator;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class PercentageCoupon extends Coupon {
    private static final long serialVersionUID = 1L;

    private BigDecimal percentage;

    public PercentageCoupon(String code, BigDecimal minOrderValue, boolean active, BigDecimal percentage, LocalDate expirationDate) throws ValidationException {
        super(code, minOrderValue, active, expirationDate);
        setPercentage(percentage);
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) throws ValidationException{
        Validator.validatePositive(percentage, "percentual de desconto");
        if(percentage.compareTo(BigDecimal.valueOf(100)) > 0){
            throw new ValidationException("O percentual de desconto não pode ser maior que 100%.");
        }
        this.percentage = percentage;
    }

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal){
        if(!isApplicable(subtotal)){ //verifica se o cupom está ativo
            return BigDecimal.ZERO;
        }
        return subtotal.multiply(percentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        // multiplica o subtotal pela porcentagem e divide por 100, mantendo 2 casas decimais (centavos)
        // com arredondamento comercial padrão (HALF_UP: arredonda para cima a partir de 0,005)

    }
}
