package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.config.SecurityConfig;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.*;
import cz.cvut.fel.ear.helpers.BookGenerator;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(BookDao.class)
@ActiveProfiles("test")
class BookDaoTest {

    @Autowired
    private BookDao bookDao;

    @Autowired
    private EntityManager em;

    private Book book1;
    private Book book2;
    private Author author1;
    private User testUser;

    @BeforeEach
    void setUp() {
        author1 = new Author("John", "Doe");
        em.persist(author1);

        book1 = BookGenerator.generateBook(1);
        book1.setAuthors(List.of(author1));
        book1.setGenre(List.of(Genre.FANTASY));

        book2 = BookGenerator.generateBook(2);
        book2.setAuthors(List.of(author1));
        book2.setGenre(List.of(Genre.FANTASY));
        book2.setAvailableCopies(0);

        testUser = UserGenerator.generateUser(99, Role.ROLE_MEMBER);
        em.persist(testUser);

        bookDao.persist(book1);
        bookDao.persist(book2);
    }

    @Test
    void findByIsbn_shouldReturnCorrectBook() {
        Book found = bookDao.findByIsbn(book1.getIsbn());
        assertNotNull(found);
        assertEquals(book1.getTitle(), found.getTitle());
    }

    @Test
    void findByIsbn_shouldReturnNullIfNotFound() {
        Book found = bookDao.findByIsbn("nonexistent");
        assertNull(found);
    }

    @Test
    void findByAuthor_shouldReturnBooksByGivenAuthor() {
        List<Book> results = bookDao.findByAuthor(author1);
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(b -> b.getIsbn().equals(book1.getIsbn())));
        assertTrue(results.stream().anyMatch(b -> b.getIsbn().equals(book2.getIsbn())));
    }

    @Test
    void findByTitle_shouldReturnBookWithPartialMatch() {
        Book found = bookDao.findByTitle("Book 1");
        assertNotNull(found);
        assertEquals(book1.getIsbn(), found.getIsbn());
    }

    @Test
    void findByGenre_shouldReturnBooksOfGenre() {
        List<Book> results = bookDao.findByGenre(Genre.FANTASY);
        assertEquals(2, results.size());
        for (Book b : results) {
            assertTrue(b.getGenre().contains(Genre.FANTASY));
        }
    }

    @Test
    void findAvailableBooks_shouldReturnOnlyBooksWithCopiesLeft() {
        List<Book> results = bookDao.findAvailableBooks();
        assertEquals(1, results.size());
        assertTrue(results.get(0).getAvailableCopies() > 0);
        assertEquals(book1.getIsbn(), results.get(0).getIsbn());
    }

    @Test
    void bookComments_shouldBeOrderedByCreatedAtDescending() {
        Comment oldest = new Comment("Oldest comment", testUser, book1);
        oldest.setCreatedAt(LocalDateTime.now().minusDays(3));

        Comment middle = new Comment("Middle comment", testUser, book1);
        middle.setCreatedAt(LocalDateTime.now().minusDays(1));

        Comment newest = new Comment("Newest comment", testUser, book1);
        newest.setCreatedAt(LocalDateTime.now());

        em.persist(oldest);
        em.persist(middle);
        em.persist(newest);
        em.flush();
        em.clear();

        Book reloadedBook = bookDao.find(book1.getId());
        List<Comment> orderedComments = reloadedBook.getComments();

        assertEquals(3, orderedComments.size());
        assertEquals("Newest comment", orderedComments.get(0).getText());
        assertEquals("Middle comment", orderedComments.get(1).getText());
        assertEquals("Oldest comment", orderedComments.get(2).getText());
    }


}
