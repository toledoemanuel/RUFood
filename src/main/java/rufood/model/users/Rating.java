// Autor: Gabriel Moljo Domingues
// Matrícula: 202576024

package rufood.model.users;

import java.io.Serializable;
import java.time.LocalDate;
import rufood.exception.ValidationException;

public class Rating implements Serializable {
    private int stars;
    private String comment;
    private LocalDate date;
    private Customer author;

    public Rating(Customer author, int stars, String comment) throws ValidationException {
        this.author = author;
        this.stars = stars;
        this.comment = (comment != null) ? comment.trim() : null;
        this.date = LocalDate.now();
        validate();
    }

    public void validate() throws ValidationException {
        if (author == null) {
            throw new ValidationException("O cliente autor da avaliação não pode ser nulo.");
        }
        if (stars < 1 || stars > 5) {
            throw new ValidationException("A avaliação deve ter entre 1 e 5 estrelas.");
        }
    }

    public int getStars() {
        return stars;
    }

    public String getComment() {
        return comment;
    }

    public LocalDate getDate() {
        return date;
    }

    public Customer getAuthor() {
        return author;
    }
}


