// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.model.orders;

import java.math.BigDecimal;

public final class DeliveryFeeCalculator {
    public static final BigDecimal BASE_FEE = new BigDecimal("5.00");
    public static final BigDecimal FEE_PER_KM = new BigDecimal("1.50");

    private DeliveryFeeCalculator() {
    }

    public static BigDecimal calculate(int distance) {
        return BASE_FEE.add(FEE_PER_KM.multiply(new BigDecimal(distance)));
    }
}
