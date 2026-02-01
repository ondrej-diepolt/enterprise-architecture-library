package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dao.CommentDao;
import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.exception.AuthorizationException;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Comment;
import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CommentService {
    private final CommentDao commentDao;
    private final BookDao bookDao;
    private final UserDao userDao;

    @Autowired
    public CommentService(CommentDao commentDao, BookDao bookDao, UserDao userDao) {
        this.commentDao = commentDao;
        this.bookDao = bookDao;
        this.userDao = userDao;
    }

    @PreAuthorize("isAuthenticated()")
    public Comment createComment(Integer bookId, String text) {
        if (bookId==null) throw new InvalidArgumentException("Book id cannot be null.");
        if (text==null) throw new InvalidArgumentException("Text cannot be null.");

        Book book = bookDao.find(bookId);
        User user = SecurityUtils.getCurrentUser();
        if (book==null) {
            throw new NotFoundException("Book with id " + bookId + " not found");
        }


        Comment comment = new Comment();
        comment.setBook(book);
        comment.setUser(user);
        comment.setText(text);
        comment.setCreatedAt(LocalDateTime.now());

        commentDao.persist(comment);
        return comment;
    }

    @PreAuthorize("isAuthenticated()")
    public void deleteComment(Integer commentId) {
        if (commentId==null) throw new InvalidArgumentException("Comment id cannot be null.");

        User user = SecurityUtils.getCurrentUser();
        Comment comment = commentDao.find(commentId);

        if (comment == null) {
            throw new NotFoundException("Comment with id " + commentId + " not found.");
        }

        boolean isOwner = comment.getUser().getId().equals(user.getId());
        boolean isAdmin = user.isAdmin();

        if (!isOwner && !isAdmin) {
            throw new AuthorizationException("You are not allowed to delete this comment");
        }

        commentDao.remove(comment);
    }


    public Comment findComment(Integer commentId) {
        if (commentId==null) throw new InvalidArgumentException("Comment id cannot be null.");
        Comment comment = commentDao.find(commentId);
        if (comment == null) throw new NotFoundException("Comment with id " + commentId + " not found.");
        return comment;
    }

    @PostFilter("hasRole('ROLE_ADMIN') or filterObject.user.username == authentication.name")
    public List<Comment> findAllComments() {
        return commentDao.findAll();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<Comment> findCommentsByUser(Integer userId) {
        if (userId == null) throw new InvalidArgumentException("User id cannot be null.");

        User requestedUser = userDao.find(userId);
        if (requestedUser == null) {
            throw new NotFoundException("User with id " + userId + " not found.");
        }

        return requestedUser.getComments();
    }

    public List<Comment> findCommentsByBook(Integer bookId) {
        if (bookId==null) throw new InvalidArgumentException("Book id cannot be null.");
        Book book = bookDao.find(bookId);
        if (book == null) throw new NotFoundException("Book with id " + bookId + " not found.");
        return book.getComments();
    }

    @PreAuthorize("isAuthenticated()")
    public Comment updateComment(Integer commentId, String newText) {
        if (commentId==null) throw new InvalidArgumentException("Comment id cannot be null.");
        if (newText==null) throw new InvalidArgumentException("New text cannot be null.");

        User user = SecurityUtils.getCurrentUser();
        Comment comment = commentDao.find(commentId);

        if (comment == null) throw new NotFoundException("Comment not found");

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new AuthorizationException("You are not allowed to update this comment");
        }

        comment.setText(newText);
        commentDao.update(comment);
        return comment;
    }
}