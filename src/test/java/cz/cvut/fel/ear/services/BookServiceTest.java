package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.AuthorDao;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dto.BookDto;
import cz.cvut.fel.ear.dto.mapper.BookMapper;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.helpers.AuthorGenerator;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;

import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class BookServiceTest {

    @Autowired
    private BookService bookService;
    @Autowired
    private BookDao bookDao;
    @Autowired
    private BookMapper bookMapper;
    private Book book;
    private BookDto newBookDto;
    @Autowired
    private AuthorDao authorDao;

    @BeforeEach
    void setUp() {
        book = BookGenerator.generateBook(1);
        book.setGenre(new ArrayList<>(List.of(Genre.FANTASY)));
        bookDao.persist(book);
        book.setTitle("New title");
        newBookDto = bookMapper.toDto(book);
    }


    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void adminCanCreateBookSuccessfully() {
        List<Author> authors = AuthorGenerator.generateAuthors(5);
        authorDao.persist(authors);

        Book newBook = BookGenerator.generateBook(3);
        newBook.setTitle("Test Book");
        newBook.setIsbn("12345");

        newBook.setAuthors(authors);
        BookDto newBookDto = bookMapper.toDto(newBook);


        bookService.createBook(newBookDto);

        Book book = bookDao.findByTitle("Test Book");
        assertNotNull(book);
        assertEquals("Test Book", book.getTitle());
        assertEquals("12345", book.getIsbn());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void nonAdminCannotCreateBook() {
        Book newBook = BookGenerator.generateBook(1);
        assertThrows(AuthorizationDeniedException.class,
                () -> bookService.createBook(bookMapper.toDto(newBook)));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void adminCanUpdateBookSuccessfully() {
        book.setTitle("New Title");

        bookService.update(book.getId(), newBookDto);
        assertEquals("New title", bookDao.find(book.getId()).getTitle());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void nonAdminCannotUpdateBook() {
        assertThrows(AuthorizationDeniedException.class, () -> bookService.update(book.getId(),newBookDto));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void adminCanRemoveBookSuccessfully() {
        Integer id = book.getId();
        bookService.remove(book);
        assertNull(bookDao.find(id));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void nonAdminCannotRemoveBook() {
        assertThrows(AuthorizationDeniedException.class, () -> bookService.remove(book));
        assertNotNull(bookDao.find(book.getId()));
    }

    @Test
    void findByIsbnNotFound() {
        assertThrows(NotFoundException.class, () -> bookService.findByIsbn("123"));
    }

    @Test
    void findAvailableBooksReturnsOnlyAvailableBooks() {
        Book notAvailable = BookGenerator.generateBook(2);
        notAvailable.setAvailableCopies(0);
        bookDao.persist(notAvailable);

        List<Book> result = bookService.findAvailableBooks();

        assertEquals(1, result.size());
        assertEquals(book, result.get(0));
    }

    @Test
    void findByGenre() {
        Book second = BookGenerator.generateBook(2);
        second.setGenre(new ArrayList<>(List.of(Genre.ROMANCE)));
        bookDao.persist(second);

        List<Book> result = bookService.findByGenre(Genre.FANTASY);

        assertEquals(1, result.size());
        assertEquals(book, result.get(0));
    }
}
