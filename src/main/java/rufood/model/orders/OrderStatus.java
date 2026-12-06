// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.model.orders;

public enum OrderStatus {
    DRAFT("Rascunho"), // pedido sendo montado pelo cliente, ainda não enviado ao restaurante
    AWAITING_ACCEPTANCE("Aguardando aceite"),
    PREPARING("Em preparo"),
    OUT_FOR_DELIVERY("Saiu para entrega"),
    DELIVERED("Entregue"),
    REJECTED("Recusado");

    // nome mostrado para o usuário nas telas (com acentos e espaços)
    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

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
