package cz.cvut.fel.ear.helpers;

import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Book;

import java.util.ArrayList;
import java.util.List;

public class AuthorGenerator {

    public static Author generateAuthor(int index) {
        Author author = new Author();
        author.setFirstName("First_Name:" + index);
        author.setLastName("Last_Name:" + index);
        return author;
    }

    public static List<Author> generateAuthors(int count) {
        List<Author> authors = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            authors.add(generateAuthor(i));
        }
        return authors;
    }

    public static List<Author> generateAuthorsForBook(int count, Book book) {
        List<Author> authors = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Author author = generateAuthor(i);
            authors.add(author);
            book.getAuthors().add(author);
        }
        return authors;
    }
}
