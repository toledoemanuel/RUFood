// Autor: Emanuel Nunes Gonçalves Toledo e Gabriel Moljo Domingues
// Matrícula: 202535022 e 202576024

package rufood.model.users;

import java.io.Serializable;
import java.time.LocalDate;
import rufood.exception.ValidationException;

public class Rating implements Serializable {
    private static final long serialVersionUID = 1L;

    private int stars;
    private String comment;
    private LocalDate date;
    private Customer author;

    public Rating(Customer author, int stars, String comment) throws ValidationException 
    {
        setAuthor(author);
        setStars(stars);
        setComment(comment);
        setDate(date);
    }

    private void setStars(int stars) throws ValidationException
    {
        if (stars < 1 || stars > 5)
            throw new ValidationException("A avaliação deve ter entre 1 e 5 estrelas");
        this.stars = stars;
    }

    public int getStars() {
        return stars;
    }

    private void setComment(String comment)
    {
        this.comment = (comment != null) ? comment.trim() : null;
    }

    public String getComment() {
        return comment;
    }

    private void setDate(LocalDate date)
    {
        this.date = LocalDate.now();
    }

    public LocalDate getDate() {
        return date;
    }

    private void setAuthor(Customer author) throws ValidationException
    {
        if (author == null)
            throw new ValidationException("O cliente autor da avaliação não pode ser nulo.");
        this.author = author;
    }

    public Customer getAuthor() 
    {
        return author;
    }
}


