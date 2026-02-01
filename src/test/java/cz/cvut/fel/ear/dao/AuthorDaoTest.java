package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.config.SecurityConfig;
import cz.cvut.fel.ear.model.Author;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(AuthorDao.class)
@ActiveProfiles("test")
class AuthorDaoTest {

    @Autowired
    private AuthorDao authorDao;

    private Author author1;

    @BeforeEach
    void setUp() {
        author1 = new Author("John", "Doe");
        authorDao.persist(author1);
    }

    @Test
    void findByFullName_shouldReturnAuthor() {
        Author found = authorDao.findByFullName("John", "Doe");
        assertNotNull(found);
        assertEquals(found.getFirstName(), "John");
        assertEquals(found.getLastName(), "Doe");
    }

    @Test
    void findByFullName_shouldReturnNullIfNotFound() {
        Author found = authorDao.findByFullName("Jane", "Doe");
        assertNull(found);
    }
}
