package cz.cvut.fel.ear.dto;

import java.time.LocalDate;
import java.util.List;

public record BookDto(
        Integer id,
        String title,
        String isbn,
        String description,
        LocalDate publishedDate,
        Integer totalCopies,
        Integer availableCopies,
        List<String> genres,
        List<String> authors
) {}
