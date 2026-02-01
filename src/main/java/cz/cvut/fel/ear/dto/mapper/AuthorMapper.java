package cz.cvut.fel.ear.dto.mapper;

import cz.cvut.fel.ear.dto.AuthorDto;
import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Book;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class AuthorMapper {

    public AuthorDto toDto(Author author) {
        if (author == null) return null;

        return new AuthorDto(
                author.getId(),
                author.getFirstName(),
                author.getLastName(),
                author.getBooks() == null ? null :
                        author.getBooks().stream()
                                .map(Book::getTitle)
                                .collect(Collectors.toList())
        );
    }
}
