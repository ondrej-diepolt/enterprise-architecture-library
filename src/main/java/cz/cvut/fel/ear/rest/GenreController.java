package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.dto.BookDto;
import cz.cvut.fel.ear.dto.mapper.BookMapper;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.model.Genre;
import cz.cvut.fel.ear.services.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/genres")
public class GenreController {
    private final BookService bookService;
    private final BookMapper bookMapper;

    @Autowired
    public GenreController(BookService bookService,  BookMapper bookMapper) {
        this.bookService = bookService;
        this.bookMapper = bookMapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Genre> getAllGenres() {
        return Arrays.asList(Genre.values());
    }

    @GetMapping(value = "/{genre}",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<BookDto> getBooksByGenre(@PathVariable("genre") String genre) {
        Genre genreEnum;
        try {
            genreEnum = Genre.valueOf(genre.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Invalid genre: " + genre);
        }
        return bookService.findByGenre(genreEnum).stream().map(bookMapper::toDto).collect(Collectors.toList());
    }
}
