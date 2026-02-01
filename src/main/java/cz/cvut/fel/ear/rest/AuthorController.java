package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.dto.AuthorDto;
import cz.cvut.fel.ear.dto.BookDto;
import cz.cvut.fel.ear.dto.mapper.AuthorMapper;
import cz.cvut.fel.ear.dto.mapper.BookMapper;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.services.AuthorService;
import cz.cvut.fel.ear.services.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/authors")
public class AuthorController {
    private final AuthorService authorService;
    private final AuthorMapper authorMapper;
    private final BookService bookService;
    private final BookMapper bookMapper;

    @Autowired
    public AuthorController(AuthorService authorService, AuthorMapper authorMapper, BookService bookService, BookMapper bookMapper) {
        this.authorService = authorService;
        this.authorMapper = authorMapper;
        this.bookService = bookService;
        this.bookMapper = bookMapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AuthorDto> getAuthors() {
        return authorService.findAll().stream()
                .map(authorMapper::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping(value = "/{authorId}/books",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BookDto> getBooks(@PathVariable("authorId") Integer authorId) {
        if (authorId == null) throw new InvalidArgumentException("authorId cannot be null");
        Author author = authorService.findById(authorId);

        return bookService.findByAuthor(author).stream()
                .map(bookMapper::toDto)
                .collect(Collectors.toList());
    }
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE,
                consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorDto createAuthor(@RequestBody AuthorDto authorDto) {
        if (authorDto == null) throw new InvalidArgumentException("authorDto cannot be null");

        Author author = authorService.createAuthor(authorDto);
        return authorMapper.toDto(author);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping(value = "/{authorId}",
                produces = MediaType.APPLICATION_JSON_VALUE,
                consumes = MediaType.APPLICATION_JSON_VALUE)
    public AuthorDto updateAuthor(@PathVariable("authorId") Integer authorId, @RequestBody AuthorDto authorDto){
        if (authorId == null) throw new InvalidArgumentException("authorId cannot be null");
        if (authorDto == null) throw new InvalidArgumentException("authorDto cannot be null");

        Author author = authorService.updateAuthor(authorId, authorDto);
        return authorMapper.toDto(author);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping(value = "/{authorId}")
    public void deleteAuthor(@PathVariable("authorId") Integer authorId) {
        if (authorId == null) throw new InvalidArgumentException("authorId cannot be null");
        authorService.deleteAuthor(authorId);
    }
}