package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Genre;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class GenreControllerTest {

    @Autowired
    private BookDao bookDao;
    @Autowired
    private GenreController genreController;

    private MockMvc mockMvc;

    private List<Book> books;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(genreController).build();

        books = BookGenerator.generateBooks(3);
        books.get(0).setGenre(List.of(Genre.FANTASY));
        books.get(1).setGenre(List.of(Genre.FANTASY, Genre.ROMANCE));
        books.get(2).setGenre(List.of(Genre.THRILLER));

        bookDao.persist(books);
    }

    @Test
    void getAllGenresReturnsAllEnumValues() throws Exception {
        mockMvc.perform(get("/genres")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(Genre.values().length)))
                .andExpect(jsonPath("$[0]", is(Genre.values()[0].name())));
    }

    @Test
    void getBooksByGenreReturnsMatchingBooks() throws Exception {
        mockMvc.perform(get("/genres/fantasy")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is(books.get(0).getTitle())))
                .andExpect(jsonPath("$[1].title", is(books.get(1).getTitle())));
    }

}
