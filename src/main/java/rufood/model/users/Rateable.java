// Autor: Gabriel Moljo Domingues
// Matrícula: 202576024

package rufood.model.users;

public interface Rateable {
    void addRating(Rating rating);
    double getAverageRating();
}