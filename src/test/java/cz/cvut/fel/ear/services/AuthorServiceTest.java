package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.AuthorDao;
import cz.cvut.fel.ear.dto.mapper.AuthorMapper;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.helpers.AuthorGenerator;
import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class AuthorServiceTest {

    @Autowired
    private AuthorService authorService;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private AuthorMapper authorMapper;

    private Author author;
    private Author author2;

    @BeforeEach
    void setUp() {
        author = AuthorGenerator.generateAuthor(0);
        author2 = AuthorGenerator.generateAuthor(1);
        authorDao.persist(author2);
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void createAuthor_PersistsAuthor_WhenUserIsAdmin() {
        Author result = authorService.createAuthor(authorMapper.toDto(author));

        Author found = authorDao.find(result.getId());
        assertNotNull(found);
        assertEquals(author.getFirstName(), found.getFirstName());
        assertEquals(author.getLastName(), found.getLastName());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void createAuthor_ThrowsInvalidArgument_whenNameExists() {
        Author result = authorService.createAuthor(authorMapper.toDto(author));
        String first = result.getFirstName();
        String last = result.getLastName();
        Author newAuthor = new Author(first, last);
        assertThrows(InvalidArgumentException.class, () -> authorService.createAuthor(new AuthorMapper().toDto(newAuthor)));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void createAuthor_ThrowsException_WhenUserIsNotAdmin() {
        assertThrows(AccessDeniedException.class, () ->
                authorService.createAuthor(authorMapper.toDto(author))
        );

        List<Author> authors = authorDao.findAll();
        assertEquals(1, authors.size());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void updateAuthor_ThrowsInvalidArgument_whenNameExists() {
        authorDao.persist(author);
        assertThrows(InvalidArgumentException.class, () ->authorService.updateAuthor(author2.getId(), authorMapper.toDto(author)));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void updateAuthor_UpdatesAuthor_WhenUserIsAdmin() {
        author2.setLastName("UpdatedLastName");
        authorService.updateAuthor(author2.getId(), authorMapper.toDto(author2));

        Author updated = authorDao.find(author2.getId());
        assertEquals("UpdatedLastName", updated.getLastName());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void updateAuthor_ThrowsException_WhenUserIsNotAdmin() {
        author2.setLastName("UpdatedLastName");

        assertThrows(AccessDeniedException.class, () ->
                authorService.updateAuthor(author2.getId(), authorMapper.toDto(author2))
        );
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void deleteAuthor_RemovesAuthor_WhenUserIsAdmin() {
        authorService.deleteAuthor(author2.getId());

        Author found =  authorDao.find(author2.getId());
        assertNull(found);
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void deleteAuthor_ThrowsException_WhenUserIsNotAdmin() {
        assertThrows(AccessDeniedException.class, () ->
                authorService.deleteAuthor(author2.getId())
        );

        assertNotNull(authorDao.find(author2.getId()));
    }

    @Test
    void findAll_ReturnsAllAuthors() {
        authorDao.persist(author);
        List<Author> authors = authorService.findAll();
        assertEquals(2, authors.size());
        assertEquals(author, authors.get(1));
    }

    @Test
    void findById_ReturnsAuthor_WhenExists() {
        Author found = authorService.findById(author2.getId());
        assertEquals(author2.getFirstName(), found.getFirstName());
        assertEquals(author2.getLastName(), found.getLastName());
    }

    @Test
    void findByName_ReturnsAuthor_WhenFound() {
        Author found = authorService.findByName(author2.getFirstName(), author2.getLastName());
        assertEquals(author2.getId(), found.getId());
    }

    @Test
    void findByName_ThrowsNotFoundException_WhenNotFound() {
        assertThrows(NotFoundException.class, () -> authorService.findByName("Nonexistent", "Author"));
    }

    @Test
    void findByName_ThrowsNullPointerException_WhenFirstNameNull() {
        assertThrows(InvalidArgumentException.class, () -> authorService.findByName(null, "Doe"));
    }

    @Test
    void findByName_ThrowsNullPointerException_WhenLastNameNull() {
        assertThrows(InvalidArgumentException.class, () -> authorService.findByName("John", null));
    }
}