package cz.cvut.fel.ear.dto.mapper;

import cz.cvut.fel.ear.dto.CommentDto;
import cz.cvut.fel.ear.model.Comment;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    public CommentDto toDto(Comment comment) {
        if (comment == null) return null;

        return new CommentDto(
                comment.getId(),
                comment.getUser() != null ? comment.getUser().getUsername() : null,
                comment.getBook() != null ? comment.getBook().getTitle() : null,
                comment.getCreatedAt(),
                comment.getText()
        );
    }
}
