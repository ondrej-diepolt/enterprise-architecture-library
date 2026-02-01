package cz.cvut.fel.ear.dto.mapper;
import cz.cvut.fel.ear.dto.BookDto;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Author;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class BookMapper {

    public BookDto toDto(Book book) {
        if (book == null) return null;

        return new BookDto(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getDescription(),
                book.getPublishedDate(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getGenre() == null ? null :
                        book.getGenre().stream().map(Enum::name).collect(Collectors.toList()),
                book.getAuthors() == null ? null :
                        book.getAuthors().stream().map(Author::getName).collect(Collectors.toList())
        );
    }

}