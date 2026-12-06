// Autor: Lucas de Castro Rocha
// Matrícula: 202576026

package rufood.model.orders;

import rufood.exception.ValidationException;
import java.time.LocalDate;


import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

public abstract class Coupon implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private BigDecimal minOrderValue;
    private boolean active;
    private LocalDate expirationDate;

    public Coupon(String code, BigDecimal minOrderValue, boolean active, LocalDate expirationDate) throws ValidationException {
        setCode(code);
        setMinOrderValue(minOrderValue);
        setActive(active);
        setExpirationDate(expirationDate);
    }
    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) throws ValidationException {
        if (expirationDate == null) {
            throw new ValidationException("A data de validade do cupom é obrigatória.");
        }
        this.expirationDate = expirationDate;
    }

    public boolean isValid(LocalDate date) {
        return date != null && expirationDate != null && !date.isAfter(expirationDate);
    }

    public String getCode(){
        return code;
    }

    public void setCode(String code) throws ValidationException{
        if (code == null || code.isBlank()) {
            throw new ValidationException("O código do cupom é obrigatório.");
        }
        this.code = code.trim().toUpperCase();
    }

    public BigDecimal getMinOrderValue() {
        return minOrderValue;
    }

    public void setMinOrderValue(BigDecimal minOrderValue) throws  ValidationException{
        if (minOrderValue == null) {
            this.minOrderValue = BigDecimal.ZERO;
            return;
        }
        if (minOrderValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("O valor mínimo do pedido não pode ser negativo.");
        }
        this.minOrderValue = minOrderValue;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active){
        this.active = active;
    }

    public boolean isApplicable(BigDecimal subtotal){
        if(!active || subtotal == null){
            return false;
        }
        return subtotal.compareTo(minOrderValue) >= 0;
        //compareTo retorna: -1 (se subtotal < minOrderValue), 0 (se forem iguais) ou 1 (se subtotal > minOrderValue)
        //***objetos BigDecimal não aceitam operadores como ">="
    }

    public abstract BigDecimal calculateDiscount(BigDecimal subtotal);

    // compara cupons apenas pelo código (ex: "RU10"), ignorando se um é PercentageCoupon e outro é FixedAmountCoupon
    // isso impede que um restaurante crie dois cupons diferentes com o mesmo código e permite buscar/remover pelo código

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coupon coupon)) return false;
        return Objects.equals(code, coupon.code);
    }

    // gera o código numérico de busca usando o mesmo "code" do equals para manter o contrato no hash
    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
