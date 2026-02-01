package cz.cvut.fel.ear.helpers;

import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Comment;
import cz.cvut.fel.ear.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommentGenerator {

    public static Comment generateComment(String text, User user, Book book) {
        Comment comment = new Comment();
        comment.setText(text);
        comment.setUser(user);
        comment.setBook(book);
        comment.setCreatedAt(LocalDateTime.now());

        if (!user.getComments().contains(comment)) {
            user.addComment(comment);
        }
        if (!book.getComments().contains(comment)) {
            book.addComment(comment);
        }

        return comment;
    }

    public static List<Comment> generateCommentsForBook(List<User> users, Book book) {
        List<Comment> comments = new ArrayList<>();
        int id = 0;
        for (User user : users) {
            comments.add(generateComment("Comment by " + user.getUsername()+ " num:" + id, user, book));
            id++;
        }
        return comments;
    }

    public static List<Comment> generateCommentsForUser(User user, List<Book> books) {
        List<Comment> comments = new ArrayList<>();
        int id = 0;
        for (Book book : books) {
            comments.add(generateComment("Comment for " + book.getTitle()+ " num:" + id, user, book));
            id++;
        }
        return comments;
    }
}
