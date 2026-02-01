package cz.cvut.fel.ear.helpers;

import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Book;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookGenerator {

    public static Book generateBook(int index) {
        Book book = new Book();
        book.setTitle("Book " + index);
        book.setIsbn("ISBN-" + index);
        book.setPublishedDate(LocalDate.now().minusDays(index));
        book.setTotalCopies(10);
        book.setAvailableCopies(10);
        book.setComments(new ArrayList<>());
        return book;
    }

    public static List<Book> generateBooks(int count) {
        List<Book> books = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            books.add(generateBook(i));
        }
        return books;
    }

    public static List<Book> generateBooksForAuthor(Author author, int count) {
        List<Book> books = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Book book = generateBook(i);
            book.getAuthors().add(author);
            books.add(book);
            author.getBooks().add(book);
        }
        return books;
    }
}
