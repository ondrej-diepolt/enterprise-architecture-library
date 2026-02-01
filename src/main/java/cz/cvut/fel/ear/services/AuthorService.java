package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.dao.AuthorDao;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dto.AuthorDto;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.exception.BadRequestException;
import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Book;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class AuthorService {
    private final AuthorDao authorDao;
    private final BookDao bookDao;

    @Autowired
    public AuthorService(AuthorDao authorDao, BookDao bookDao) {
        this.authorDao = authorDao;
        this.bookDao = bookDao;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Author createAuthor(AuthorDto authorDto) {
        if (authorDto == null) throw new InvalidArgumentException("Author cannot be null");
        if (authorDto.firstName() == null) throw new InvalidArgumentException("Author has to have a first name");
        if (authorDto.lastName() == null) throw new InvalidArgumentException("Author has to have a last name");

        Author author = new Author();
        author.setFirstName(authorDto.firstName());
        author.setLastName(authorDto.lastName());
        if (authorDao.findByFullName(author.getFirstName(), author.getLastName()) != null)
            throw new InvalidArgumentException("Author already exists");

        authorDao.persist(author);

        List<Book> books = resolveBooks(authorDto.books());

        for (Book book : books) {
            book.getAuthors().add(author);
        }
        author.setBooks(books);


        return author;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Author updateAuthor(Integer authorId, AuthorDto authorDto) {
        if (authorId == null) throw new InvalidArgumentException("Id cannot be null");
        if (authorDto == null) throw new InvalidArgumentException("AuthorDto cannot be null");

        Author author = findById(authorId);
        Author nameAuthor = authorDao.findByFullName(authorDto.firstName(), authorDto.lastName());
        if (nameAuthor != null && !nameAuthor.equals(author))
            throw new InvalidArgumentException("Author already exists");

        if (!Objects.equals(authorDto.id(), authorId)) {
            throw new BadRequestException("ID in body does not match ID in path");
        }

        if (!Objects.equals(author.getFirstName(), authorDto.firstName())) {
            author.setFirstName(authorDto.firstName());
        }
        if (!Objects.equals(author.getLastName(), authorDto.lastName())) {
            author.setLastName(authorDto.lastName());
        }

        if (authorDto.books() != null) {
            List<Book> newBooks = resolveBooks(authorDto.books());

            for (Book book : new ArrayList<>(author.getBooks())) {
                book.getAuthors().remove(author);
            }

            for (Book book : newBooks) {
                book.getAuthors().add(author);
            }

            author.setBooks(newBooks);
        }

        authorDao.update(author);
        return author;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void deleteAuthor(Integer authorId) {
        if (authorId == null) throw new InvalidArgumentException("Id cannot be null");
        Author author = findById(authorId);

        // FIX: clean owning side
        for (Book book : new ArrayList<>(author.getBooks())) {
            book.getAuthors().remove(author);
        }

        authorDao.remove(author);
    }

    public List<Author> findAll() {
        return authorDao.findAll();
    }

    public Author findById(Integer id) {
        if (id < 0) throw new InvalidArgumentException("Id cannot be negative");
        Author author= authorDao.find(id);
        if (author == null) throw new NotFoundException("Author not found");
        return author;
    }

    public Author findByName(String firstName, String lastName) {
        if (firstName == null) throw new InvalidArgumentException("First name cannot be null");
        if (lastName == null) throw new InvalidArgumentException("Last name cannot be null");

        Author author = authorDao.findByFullName(firstName, lastName);
        if (author == null) {
            throw new NotFoundException("Author " + firstName + " " + lastName + " not found.");
        }
        return author;
    }

    private List<Book> resolveBooks(List<String> bookTitles) {
        List<Book> books = new ArrayList<>();
        if (bookTitles == null) return books;

        for (String bookTitle : bookTitles) {
            Book book = bookDao.findByTitle(bookTitle);
            if (book == null) {
                throw new NotFoundException("Book with title " + bookTitle + " not found");
            }
            books.add(book);
        }
        return books;
    }
}
