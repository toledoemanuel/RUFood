// Autor: Gabriel Moljo Domingues
// Matrícula: 202576024

package rufood.model.users;

// interface pra quem pode receber nota (motoboy e restaurante)
// deixei fora de User pq cliente nao recebe avaliacao
public interface Rateable {
    void addRating(Rating rating);
    double getAverageRating();
}