// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.model.orders;

public enum OrderStatus {
    DRAFT, // pedido sendo montado pelo cliente, ainda não enviado ao restaurante
    AWAITING_ACCEPTANCE,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    REJECTED;

    public boolean canTransitionTo(OrderStatus next) {
        switch (this) {
            case DRAFT:
                return next == AWAITING_ACCEPTANCE;
            case AWAITING_ACCEPTANCE:
                return next == PREPARING || next == REJECTED;
            case PREPARING:
                return next == OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY:
                return next == DELIVERED;
            case DELIVERED:
            case REJECTED:
            default:
                return false;
        }
    }
}
