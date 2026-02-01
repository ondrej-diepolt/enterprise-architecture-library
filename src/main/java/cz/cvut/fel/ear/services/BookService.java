package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dto.BookDto;
import cz.cvut.fel.ear.exception.BadRequestException;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.model.Author;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Genre;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class BookService {

    private final BookDao bookDao;
    private final AuthorService authorService;

    @Autowired
    public BookService(BookDao bookDao, AuthorService authorService) {
        this.bookDao = bookDao;
        this.authorService = authorService;
    }

    public Book find(Integer id) {
        if (id == null) throw new InvalidArgumentException("ID cannot be null");
        Book book = bookDao.find(id);
        if (book == null) {
            throw new NotFoundException("Book with id " + id + " not found.");
        }
        return book;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Book createBook(BookDto bookDto) {
        if (bookDto == null) throw new InvalidArgumentException("BookDto cannot be null");
        if (bookDto.title() == null) throw new InvalidArgumentException("Title cannot be null");
        if (bookDto.isbn() == null) throw new InvalidArgumentException("ISBN cannot be null");
        if (bookDao.findByTitle(bookDto.title()) != null) throw new InvalidArgumentException("Title already exists.");
        if (bookDao.findByIsbn(bookDto.isbn()) != null) {
            throw new InvalidArgumentException("Book with ISBN " + bookDto.isbn() + " already exists.");
        }

        Book book = new Book();
        book.setIsbn(bookDto.isbn());
        book.setTitle(bookDto.title());
        book.setAvailableCopies(bookDto.availableCopies());
        book.setDescription(bookDto.description());
        book.setPublishedDate(bookDto.publishedDate());
        book.setTotalCopies(bookDto.totalCopies());
        book.setOrders(new ArrayList<>());

        book.setAuthors(resolveAuthors(bookDto.authors()));
        book.setGenre(resolveGenres(bookDto.genres()));

        bookDao.persist(book);
        return book;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Book update(Integer id, BookDto bookDto) {
        if (id == null) throw new InvalidArgumentException("ID cannot be null");
        Book book = find(id);
        Book findByTitle = bookDao.findByTitle(bookDto.title());
        Book findByIsbn = bookDao.findByIsbn(bookDto.title());
        if (findByTitle != null && !findByTitle.equals(book)) throw new InvalidArgumentException("Title already exists.");
        if (findByIsbn != null && !findByIsbn.equals(book)) {
            throw new InvalidArgumentException("Book with ISBN " + bookDto.isbn() + " already exists.");
        }

        if (!Objects.equals(bookDto.id(), book.getId())) {
            throw new BadRequestException("Book id in body does not match path id");
        }

        if (!Objects.equals(book.getTitle(), bookDto.title())) {
            book.setTitle(bookDto.title());
        }
        if (!Objects.equals(book.getIsbn(), bookDto.isbn())) {
            book.setIsbn(bookDto.isbn());
        }
        if (!Objects.equals(book.getDescription(), bookDto.description())) {
            book.setDescription(bookDto.description());
        }
        if (!Objects.equals(book.getPublishedDate(), bookDto.publishedDate())) {
            book.setPublishedDate(bookDto.publishedDate());
        }
        if (!Objects.equals(book.getTotalCopies(), bookDto.totalCopies())) {
            book.setTotalCopies(bookDto.totalCopies());
        }
        if (!Objects.equals(book.getAvailableCopies(), bookDto.availableCopies())) {
            book.setAvailableCopies(bookDto.availableCopies());
        }

        if (bookDto.authors() != null) {
            List<Author> newAuthors = resolveAuthors(bookDto.authors());
            if (!book.getAuthors().equals(newAuthors)) {
                book.setAuthors(newAuthors);
            }
        }

        if (bookDto.genres() != null) {
            List<Genre> newGenres = resolveGenres(bookDto.genres());
            if (!book.getGenre().equals(newGenres)) {
                book.setGenre(newGenres);
            }
        }

        bookDao.update(book);
        return book;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public void remove(Book book) {
        if (book == null) throw new InvalidArgumentException("Book cannot be null");
        bookDao.remove(book);
    }

    public List<Book> findAll() {
        return bookDao.findAll();
    }

    public Book findByIsbn(String isbn) {
        if (isbn == null) throw new InvalidArgumentException("ISBN cannot be null");
        Book book = bookDao.findByIsbn(isbn);
        if (book == null) {
            throw new NotFoundException("Book with ISBN " + isbn + " not found.");
        }
        return book;
    }

    public Book findByTitle(String title) {
        if (title == null) throw new InvalidArgumentException("Title cannot be null");
        Book book = bookDao.findByTitle(title);
        if (book == null) {
            throw new NotFoundException("Book with title " + title + " not found.");
        }
        return book;
    }

    public List<Book> findByGenre(Genre genre) {
        if (genre == null) throw new InvalidArgumentException("Genre cannot be null");
        return bookDao.findByGenre(genre);
    }

    public List<Book> findByAuthor(Author author) {
        if (author == null) throw new InvalidArgumentException("Author cannot be null");
        return bookDao.findByAuthor(author);
    }

    public List<Book> findAvailableBooks() {
        return bookDao.findAvailableBooks();
    }

    private List<Author> resolveAuthors(List<String> authorNames) {
        List<Author> authors = new ArrayList<>();
        if (authorNames == null) return authors;

        for (String authorName : authorNames) {
            String[] name = authorName.trim().split("\\s+");
            if (name.length < 2) {
                throw new InvalidArgumentException("Author name must be 'First Last': " + authorName);
            }
            Author author = authorService.findByName(name[0], name[1]);
            if (author == null) {
                throw new NotFoundException("Author not found: " + authorName);
            }
            authors.add(author);
        }
        return authors;
    }

    private List<Genre> resolveGenres(List<String> genreNames) {
        List<Genre> genres = new ArrayList<>();
        if (genreNames == null) return genres;

        for (String genreName : genreNames) {
            try {
                Genre genre = Genre.valueOf(genreName.toUpperCase());
                genres.add(genre);
            } catch (IllegalArgumentException e) {
                throw new InvalidArgumentException("Invalid genre: " + genreName);
            }
        }
        return genres;
    }
}