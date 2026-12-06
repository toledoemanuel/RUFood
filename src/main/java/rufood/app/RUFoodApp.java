// Autor: Enzo Neves Barata
// Matrícula: 202535023

package rufood.app;

import javax.swing.JOptionPane;

import rufood.gui.MainFrame;

public class RUFoodApp {

    public static void main(String[] args) {
        try {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao abrir o programa: " + e.getMessage());
        }
    }
}
