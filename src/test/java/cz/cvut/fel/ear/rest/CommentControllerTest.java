package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dao.CommentDao;
import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.environment.Environment;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.helpers.GenericHelper;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Comment;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.rest.CommentController.CommentRequest;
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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class CommentControllerTest {

    @Autowired
    private CommentController commentController;

    @Autowired
    private CommentDao commentDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private BookDao bookDao;

    private MockMvc mockMvc;
    private Comment comment;
    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(commentController)
                .setControllerAdvice(new RestExceptionHandler())
                .build();

        Book book = BookGenerator.generateBook(1);
        bookDao.persist(book);

        user = UserGenerator.generateUser(1,Role.ROLE_MEMBER);
        userDao.persist(user);

        comment = new Comment();
        comment.setText("Original comment");
        comment.setBook(book);
        comment.setUser(user);
        commentDao.persist(comment);
    }

    @Test
    void getCommentsReturnsList() throws Exception {
        Environment.setCurrentUser(user);
        mockMvc.perform(get("/comments")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].text").value("Original comment"));
    }

    @Test
    void getCommentsUnauthenticated() throws Exception {
        mockMvc.perform(get("/comments"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void updateCommentUpdatesText() throws Exception {
        Environment.setCurrentUser(user);

        CommentRequest request = new CommentRequest("Updated text");

        mockMvc.perform(put("/comments/" + comment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated text"));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void deleteCommentRemovesComment() throws Exception {
        Environment.setCurrentUser(user);

        mockMvc.perform(delete("/comments/" + comment.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/comments"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void updateCommentUnauthenticated() throws Exception {
        CommentRequest request = new CommentRequest("X");

        mockMvc.perform(put("/comments/" + comment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteCommentUnauthenticated() throws Exception {
        mockMvc.perform(delete("/comments/" + comment.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void updateCommentAsAdminUnauthorised() throws Exception {
        CommentRequest request = new CommentRequest("Admin updated text");

        mockMvc.perform(put("/comments/" + comment.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void deleteCommentAsAdminRemovesComment() throws Exception {
        mockMvc.perform(delete("/comments/" + comment.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/comments")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

}
