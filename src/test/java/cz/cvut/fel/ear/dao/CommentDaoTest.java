package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.config.SecurityConfig;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.helpers.CommentGenerator;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Comment;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import({CommentDao.class, UserDao.class, BookDaoTest.class})
@ActiveProfiles("test")
class CommentDaoTest {

    @Autowired
    private CommentDao commentDao;

    @Autowired
    private BookDao bookDao;

    @Autowired
    private UserDao userDao;

    private Book book;
    private User user;
    private List<Comment> comments;

    @BeforeEach
    void setUp() {
        book = BookGenerator.generateBook(1);
        bookDao.persist(book);

        user = UserGenerator.generateUser(1, Role.ROLE_MEMBER);
        userDao.persist(user);

        comments = CommentGenerator.generateCommentsForUser(user, List.of(book));
        commentDao.persist(comments);
    }

    @Test
    void findByBook_shouldReturnAllCommentsForBook() {
        List<Comment> results = commentDao.findByBook(book);
        assertEquals(results.size(), comments.size());
    }

    @Test
    void findByUser_shouldReturnAllCommentsByUser() {
        List<Comment> results = commentDao.findByUser(user);
        assertEquals(results.size(), comments.size());
    }
}
