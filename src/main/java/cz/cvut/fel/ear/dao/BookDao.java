package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Genre;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BookDao extends BaseDao<Book>{
    public BookDao() {
        super(Book.class);
    }

    public Book findByIsbn(String isbn) {
        List<Book> results = em.createQuery(
                        "SELECT b FROM Book b WHERE b.isbn = :isbn", Book.class)
                .setParameter("isbn", isbn)
                .getResultList();

        return results.isEmpty() ? null : results.get(0);
    }

    public List<Book> findByAuthor(Author author) {
        return em.createQuery(
                        "SELECT b FROM Book b JOIN b.authors a WHERE a = :author", Book.class)
                .setParameter("author", author)
                .getResultList();
    }

    public Book findByTitle(String title) {
        List<Book> results = em.createQuery(
                        "SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))", Book.class)
                .setParameter("title", title)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public List<Book> findByGenre(Genre genre) {
        return em.createQuery(
                        "SELECT DISTINCT b FROM Book b JOIN b.genre g WHERE g = :genre", Book.class)
                .setParameter("genre", genre)
                .getResultList();
    }

    public List<Book> findAvailableBooks() {
        return em.createQuery(
                        "SELECT b FROM Book b WHERE b.availableCopies > 0", Book.class)
                .getResultList();
    }
}
