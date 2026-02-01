package cz.cvut.fel.ear.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.AuthorDao;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dto.AuthorDto;
import cz.cvut.fel.ear.dto.mapper.AuthorMapper;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.helpers.AuthorGenerator;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.helpers.GenericHelper;
import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.rest.handler.RestExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class AuthorControllerTest {

    @Autowired
    private AuthorDao authorDao;
    @Autowired
    private BookDao bookDao;
    @Autowired
    private AuthorController authorController;
    private MockMvc mockMvc;

    private List<Author> authors;
    private List<Book> books;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authorController).setControllerAdvice(new RestExceptionHandler())
                  .build();

        authors = AuthorGenerator.generateAuthors(3);
        authorDao.persist(authors);

        books = BookGenerator.generateBooksForAuthor(authors.get(0), 3);
        bookDao.persist(books);
    }

    @Test
    void getAuthorsReturnsList() throws Exception {
        mockMvc.perform(get("/authors")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(authors.size())));

        for (int i = 0; i < authors.size(); i++) {
            Author author = authors.get(i);
            mockMvc.perform(get("/authors")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$[" + i + "].firstName", is(author.getFirstName())))
                    .andExpect(jsonPath("$[" + i + "].lastName", is(author.getLastName())));
        }
    }

    @Test
    void getBooksByAuthorReturnsList() throws Exception {
        Author author = authors.get(0);

        mockMvc.perform(get("/authors/" + author.getId() + "/books")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(books.size())));

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            mockMvc.perform(get("/authors/" + author.getId() + "/books")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$[" + i + "].title", is(book.getTitle())))
                    .andExpect(jsonPath("$[" + i + "].isbn", is(book.getIsbn())));
        }
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void createAuthorPersistsAuthor() throws Exception {
        Author author = AuthorGenerator.generateAuthor(10);

        mockMvc.perform(post("/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(new AuthorMapper().toDto(author))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.firstName").value(author.getFirstName()));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void createAuthorUnauthorisedForMembers() throws Exception {
        Author author = AuthorGenerator.generateAuthor(10);

        mockMvc.perform(post("/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(new AuthorMapper().toDto(author))))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void updateAuthorUpdatesExistingAuthor() throws Exception {
        Author existing = authors.get(0);

        Author updated = AuthorGenerator.generateAuthor(99);
        updated.setId(existing.getId());

        AuthorDto dto = new AuthorMapper().toDto(updated);

        mockMvc.perform(put("/authors/" + existing.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(existing.getId()))
                .andExpect(jsonPath("$.firstName").value(updated.getFirstName()))
                .andExpect(jsonPath("$.lastName").value(updated.getLastName()));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void updateAuthorForbiddenForMember() throws Exception {
        Author existing = authors.get(0);
        AuthorDto dto = new AuthorMapper().toDto(existing);

        mockMvc.perform(put("/authors/" + existing.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void deleteAuthorRemovesAuthor() throws Exception {
        Author author = authors.get(1);

        mockMvc.perform(delete("/authors/" + author.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/authors")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(authors.size() - 1)));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void deleteAuthorForbiddenForMember() throws Exception {
        Author author = authors.get(0);

        mockMvc.perform(delete("/authors/" + author.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateAuthorWithoutAuthenticationIsUnauthorized() throws Exception {
        Author author = authors.get(0);
        AuthorDto dto = new AuthorMapper().toDto(author);

        mockMvc.perform(put("/authors/" + author.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(dto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteAuthorWithoutAuthenticationIsUnauthorized() throws Exception {
        Author author = authors.get(0);

        mockMvc.perform(delete("/authors/" + author.getId()))
                .andExpect(status().isUnauthorized());
    }

}
