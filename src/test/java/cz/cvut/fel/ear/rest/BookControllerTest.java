package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dto.BookDto;
import cz.cvut.fel.ear.dto.mapper.BookMapper;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.helpers.GenericHelper;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Comment;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.rest.handler.RestExceptionHandler;
import cz.cvut.fel.ear.services.CommentService;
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

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = cz.cvut.fel.ear.Main.class)
@ActiveProfiles("test")
class BookControllerTest {

    @Autowired
    private BookController bookController;
    @Autowired
    private CommentService commentService;
    @Autowired
    private BookDao bookDao;

    private MockMvc mockMvc;
    private List<Book> books;
    @Autowired
    private BookMapper bookMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bookController).setControllerAdvice(new RestExceptionHandler()).build();
        books = BookGenerator.generateBooks(3);
        bookDao.persist(books);
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void createBookPersistsBook() throws Exception {
        Book book = BookGenerator.generateBook(100);

        BookDto dto = bookMapper.toDto(book);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(book.getTitle()))
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void createBookForbiddenForMember() throws Exception {
        Book book = books.get(0);
        BookDto dto = bookMapper.toDto(book);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void updateBookUpdatesBook() throws Exception {
        Book book = books.get(0);
        book.setTitle("Updated Title");
        book.setIsbn("UpdatedISBN");
        BookDto dto = bookMapper.toDto(book);

        mockMvc.perform(put("/books/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.isbn").value("UpdatedISBN"));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void deleteBookRemovesBook() throws Exception {
        Book book = books.get(0);

        mockMvc.perform(delete("/books/" + book.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/books")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(books.size() - 1)));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void deleteBookForbiddenForMember() throws Exception {
        Book book = books.get(0);

        mockMvc.perform(delete("/books/" + book.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithCustomMockUser
    void createCommentPersistsComment() throws Exception {
        Book book = books.get(0);
        BookController.CommentRequest request = new BookController.CommentRequest("Nice book!");

        mockMvc.perform(post("/books/" + book.getId() + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Nice book!"));
    }

    @Test
    @WithCustomMockUser
    void updateCommentUpdatesComment() throws Exception {
        Book book = books.get(0);

        Comment created = commentService.createComment(book.getId(), "Old text");

        BookController.CommentRequest updateRequest = new BookController.CommentRequest("Updated text");

        mockMvc.perform(put("/books/" + book.getId() + "/comments/" + created.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated text"));
    }

    @Test
    @WithCustomMockUser
    void deleteCommentRemovesComment() throws Exception {
        Book book = books.get(0);
        Comment comment = commentService.createComment(book.getId(), "Temp comment");

        mockMvc.perform(delete("/books/" + book.getId() + "/comments/" + comment.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void getOrdersReturnsList() throws Exception {
        Book book = books.get(0);

        mockMvc.perform(get("/books/" + book.getId() + "/orders")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void getActiveOrdersReturnsList() throws Exception {
        Book book = books.get(0);

        mockMvc.perform(get("/books/" + book.getId() + "/orders/active")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithCustomMockUser
    void borrowBookCreatesOrder() throws Exception {
        Book book = books.get(0);
        BookController.BorrowRequest request = new BookController.BorrowRequest(7);
        LocalDate expected = LocalDate.now().plusDays(7);
        mockMvc.perform(post("/books/" + book.getId() + "/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueDate[0]").value(expected.getYear()))
                .andExpect(jsonPath("$.dueDate[1]").value(expected.getMonthValue()))
                .andExpect(jsonPath("$.dueDate[2]").value(expected.getDayOfMonth()));
    }
}