package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dao.CommentDao;
import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.environment.Environment;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.exception.AuthorizationException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.helpers.CommentGenerator;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class CommentServiceTest {

    @Autowired
    private UserDao userDao;
    @Autowired
    private BookDao bookDao;
    @Autowired
    private CommentDao commentDao;

    @Autowired
    private CommentService commentService;

    private User admin;
    private User member;
    private Book book;
    private Comment comment;

    @BeforeEach
    void setUp() {
        admin = UserGenerator.generateUser(1, Role.ROLE_ADMIN);
        admin.setUsername("adminUser");
        member = UserGenerator.generateUser(2, Role.ROLE_MEMBER);
        member.setUsername("memberUser");

        userDao.persist(admin);
        userDao.persist(member);

        book = BookGenerator.generateBook(1);
        bookDao.persist(book);

        comment = CommentGenerator.generateComment("Nice book", member, book);
        commentDao.persist(comment);
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void adminCanDeleteAnyComment() {
        commentService.deleteComment(comment.getId());
        assertFalse(commentDao.exists(comment.getId()));
    }

    @Test
    void memberCanDeleteOwnComment() {
        Environment.setCurrentUser(member);

        commentService.deleteComment(comment.getId());
        assertFalse(commentDao.exists(comment.getId()));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void memberCannotDeleteOthersComment() {
        Comment adminComment = CommentGenerator.generateComment("Admin comment", admin, book);
        commentDao.persist(adminComment);
        assertThrows(AuthorizationException.class,
                () -> commentService.deleteComment(adminComment.getId()));

        assertTrue(commentDao.exists(adminComment.getId()));
    }

    @Test
    void createCommentSuccessfully() {
        Environment.setCurrentUser(member);

        commentService.createComment(book.getId(), "Great read");

        List<Comment> comments = commentDao.findByBook(book);
        assertEquals(2, comments.size());

        Comment c = comments.stream()
                .filter(cm -> "Great read".equals(cm.getText()))
                .findFirst()
                .orElseThrow();

        assertEquals(member.getId(), c.getUser().getId());
    }

    @Test
    void createCommentThrowsWhenNotAuthenticated() {
        Environment.clearSecurityContext();

        assertThrows(AuthenticationCredentialsNotFoundException.class,
                () -> commentService.createComment(book.getId(), "Text"));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void createCommentThrowsWhenBookNotFound() {
        assertThrows(NotFoundException.class,
                () -> commentService.createComment(9999, "Text"));
    }

    @Test
    void updateCommentSuccessfully() {
        Environment.setCurrentUser(member);

        commentService.updateComment(comment.getId(), "Updated");

        Comment updated = commentDao.find(comment.getId());
        assertEquals("Updated", updated.getText());
        assertEquals(member.getId(), updated.getUser().getId());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void updateCommentThrowsIfNotOwner() {
        assertThrows(AuthorizationException.class,
                () -> commentService.updateComment(comment.getId(), "Try update"));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void findCommentsByUserSuccessfully() {
        List<Comment> comments = commentService.findCommentsByUser(member.getId());

        assertFalse(comments.isEmpty());
        assertEquals(member.getId(), comments.get(0).getUser().getId());
    }

    @Test
    void findCommentsByBookSuccessfully() {
        List<Comment> comments = commentService.findCommentsByBook(book.getId());

        assertFalse(comments.isEmpty());
        assertEquals(book.getId(), comments.get(0).getBook().getId());
    }
}