package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.dto.CommentDto;
import cz.cvut.fel.ear.dto.mapper.CommentMapper;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.model.Comment;
import cz.cvut.fel.ear.services.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;
    private final CommentMapper commentMapper;

    public record CommentRequest(String text) {}

    @Autowired
    public CommentController(CommentService commentService, CommentMapper commentMapper) {
        this.commentService = commentService;
        this.commentMapper = commentMapper;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CommentDto> getComments() {
        return commentService.findAllComments().stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping(value = "/{commentId}",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces =  MediaType.APPLICATION_JSON_VALUE)
    public CommentDto updateComment(@PathVariable("commentId") Integer commentId, @RequestBody CommentRequest request) {
        if (commentId == null) throw new InvalidArgumentException("CommentId cannot be null");
        if (request == null || request.text() == null) throw new InvalidArgumentException("Text cannot be null");

        Comment comment = commentService.updateComment(commentId, request.text());
        return commentMapper.toDto(comment);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{commentId}")
    public void deleteComment(@PathVariable("commentId") Integer commentId) {
        if (commentId == null) throw new InvalidArgumentException("CommentId cannot be null");
        commentService.deleteComment(commentId);
    }
}