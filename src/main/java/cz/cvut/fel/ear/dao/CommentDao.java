package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Comment;
import cz.cvut.fel.ear.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CommentDao extends BaseDao<Comment>{
    public CommentDao() {
        super(Comment.class);
    }

    public List<Comment> findByBook(Book book) {
        return em.createQuery(
                        "SELECT c FROM Comment c WHERE c.book = :book", Comment.class)
                .setParameter("book", book)
                .getResultList();
    }

    public List<Comment> findByUser(User user) {
        return em.createQuery(
                        "SELECT c FROM Comment c WHERE c.user = :user", Comment.class)
                .setParameter("user", user)
                .getResultList();
    }
}
