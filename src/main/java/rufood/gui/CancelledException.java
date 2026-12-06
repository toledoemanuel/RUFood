// Autor: Emanuel Nunes Gonçalves Toledo, Enzo Neves Barata, Gabriel Moljo Domingues, João Vitor Xavier Lima Silva e Lucas de Castro Rocha
// Matrícula: 202535022, 202535023, 202576024, 202535025 e 202576026

package rufood.gui;

// lançada pela classe Dialogs quando o usuário clica em cancelar (ou fecha o diálogo)
// a tela captura a exceção e interrompe a ação inteira, sem mostrar erro
public class CancelledException extends Exception {

    public CancelledException() {
        super("Cancelado.");
    }
}
