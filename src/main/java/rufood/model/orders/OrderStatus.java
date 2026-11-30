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
        return switch (this) {
            case DRAFT -> next == AWAITING_ACCEPTANCE;
            case AWAITING_ACCEPTANCE -> next == PREPARING || next == REJECTED;
            case PREPARING -> next == OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> next == DELIVERED;
            case DELIVERED, REJECTED -> false;
        };
    }
}
