// Autor: Emanuel Nunes Gonçalves Toledo
// Matrícula: 202535022

package rufood.model.users;

public enum FoodType {
    PIZZA("Pizza"),
    BURGER("Hambúrguer"),
    SUSHI("Sushi"),
    FRIED_CHICKEN("Frango frito"),
    FRIES_AND_SNACKS("Batata frita e porções"),
    JAPANESE("Comida japonesa"),
    BRAZILIAN("Comida brasileira"),
    PASTA("Massas"),
    MEXICAN("Comida mexicana"),
    SANDWICHES_AND_WRAPS("Sanduíches e wraps"),
    BARBECUE_AND_SKEWERS("Churrasco e espetinhos"),
    SALADS_AND_HEALTHY("Saladas e comida saudável"),
    CHINESE("Comida chinesa"),
    PASTRIES_AND_SNACKS("Pastéis e salgados"),
    HOT_DOG("Cachorro-quente"),
    MINAS_GERAIS("Comida mineira"),
    CREPES_AND_PANCAKES("Crepes e panquecas"),
    DESSERTS("Sobremesas"),
    ICE_CREAM_AND_ACAI("Sorvetes e açaí"),
    ARABIC("Comida árabe");

    // nome mostrado para o usuário nas telas (com acentos e espaços)
    private final String displayName;

    FoodType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}