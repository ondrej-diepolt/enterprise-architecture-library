package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.dto.BookDto;
import cz.cvut.fel.ear.dto.CommentDto;
import cz.cvut.fel.ear.dto.OrderDto;
import cz.cvut.fel.ear.dto.mapper.BookMapper;
import cz.cvut.fel.ear.dto.mapper.CommentMapper;
import cz.cvut.fel.ear.dto.mapper.OrderMapper;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.model.*;
import cz.cvut.fel.ear.services.BookService;
import cz.cvut.fel.ear.exception.BadRequestException;
import cz.cvut.fel.ear.services.CommentService;
import cz.cvut.fel.ear.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;
    private final BookMapper bookMapper;
    private final CommentService commentService;
    private final CommentMapper commentMapper;
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public record CommentRequest(String text) {}
    public record BorrowRequest(Integer days) {}


    @Autowired
    public BookController(BookService bookService, BookMapper bookMapper, CommentService commentService, CommentMapper commentMapper, OrderService orderService, OrderMapper orderMapper) {
        this.bookService = bookService;
        this.bookMapper = bookMapper;
        this.commentService = commentService;
        this.commentMapper = commentMapper;
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BookDto> getBooks() {
        return bookService.findAll().stream()
                .map(bookMapper::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping(value = "/{id}",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public BookDto getBook(@PathVariable("id") Integer id) {
        if (id == null) throw new InvalidArgumentException("BookId cannot be null");
        Book book = bookService.find(id);
        if (book == null) {
            throw new NotFoundException("Book with id " + id + " not found");
        }
        return bookMapper.toDto(book);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE,
                consumes = MediaType.APPLICATION_JSON_VALUE)
    public BookDto createBook(@RequestBody BookDto bookDto) {
        if (bookDto == null) throw new InvalidArgumentException("BookDto cannot be null");
        Book book = bookService.createBook(bookDto);

        return bookMapper.toDto(book);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping(value = "/{id}")
    public void deleteBook(@PathVariable("id") Integer id) {
        if (id == null) throw new InvalidArgumentException("BookId cannot be null");
        Book book = bookService.find(id);
        if (book == null) {
            throw new NotFoundException("Book with id " + id + " not found");
        }
        bookService.remove(book);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping(value = "/{id}",
                produces = MediaType.APPLICATION_JSON_VALUE,
                consumes = MediaType.APPLICATION_JSON_VALUE)
    public BookDto updateBook(@PathVariable("id") Integer id, @RequestBody BookDto bookDto){
        if (id == null) throw new InvalidArgumentException("BookId cannot be null");

        Book book = bookService.update(id, bookDto);
        return bookMapper.toDto(book);
    }

    @GetMapping(value = "/{id}/comments/{commentId}",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public CommentDto getComment(@PathVariable("id") Integer id, @PathVariable("commentId") Integer commentId) {
        if (id == null) throw new InvalidArgumentException("Id cannot be null");
        if (commentId == null) throw new InvalidArgumentException("CommentId cannot be null");
        Comment comment = commentService.findComment(commentId);
        if (!comment.getBook().getId().equals(id)) {
            throw new BadRequestException("Comment does not belong to the specified book");
        }

        return commentMapper.toDto(comment);
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping(value = "/{id}/comments/{commentId}",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public CommentDto updateComment(@PathVariable("id") Integer id, @PathVariable("commentId") Integer commentId, @RequestBody CommentRequest request) {
        if (id == null) throw new InvalidArgumentException("Id cannot be null");
        if (commentId == null) throw new InvalidArgumentException("CommentId cannot be null");
        if (request == null || request.text() == null) throw new InvalidArgumentException("Text cannot be null");

        Comment comment = commentService.updateComment(commentId, request.text());
        return commentMapper.toDto(comment);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}/comments/{commentId}")
    public void deleteComment(@PathVariable("id") Integer id, @PathVariable("commentId") Integer commentId) {
        if (id == null) throw new InvalidArgumentException("Id cannot be null");
        if (commentId == null) throw new InvalidArgumentException("CommentId cannot be null");
        commentService.deleteComment(commentId);
    }

    @GetMapping(value = "/{id}/comments",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CommentDto> getComments(@PathVariable("id") Integer id) {
        if (id == null) throw new InvalidArgumentException("Id cannot be null");
        return commentService.findCommentsByBook(id).stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping(value = "/{id}/comments",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public CommentDto createComment(@PathVariable("id") Integer id, @RequestBody CommentRequest request) {
        if (id == null) throw new InvalidArgumentException("Id cannot be null");
        if (request == null || request.text() == null) throw new InvalidArgumentException("Text cannot be null");

        Comment comment = commentService.createComment(id,  request.text());
        return commentMapper.toDto(comment);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/{id}/orders",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getOrders(@PathVariable Integer id) {
        if (id == null) throw new InvalidArgumentException("Id cannot be null");
        Book book = bookService.find(id);
        if (book == null) {
            throw new NotFoundException("Book with id " + id + " not found");
        }
        return orderService.getBookOrders(book).stream().map(orderMapper::toDto).collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/{id}/orders/active",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getActiveOrders(@PathVariable Integer id) {
        if (id == null) throw new InvalidArgumentException("Id cannot be null");
        Book book = bookService.find(id);
        if (book == null) {
            throw new NotFoundException("Book with id " + id + " not found");
        }
        return orderService.getBookActiveOrders(book).stream().map(orderMapper::toDto).collect(Collectors.toList());
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/borrow")
    public OrderDto borrowBook(@PathVariable("id") Integer id, @RequestBody BorrowRequest request) {
        if (request == null || request.days() == null) throw new InvalidArgumentException("Days cannot be null");
        Book book = bookService.find(id);
        if (book == null) {
            throw new NotFoundException("Book with id " + id + " not found");
        }

        Order order = orderService.borrowBook(book, request.days());
        return orderMapper.toDto(order);
    }
}
