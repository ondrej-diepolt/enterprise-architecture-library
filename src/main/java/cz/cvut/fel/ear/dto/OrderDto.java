package cz.cvut.fel.ear.dto;
import java.time.LocalDate;

public record OrderDto(
        Integer id,
        String userName,
        String book,
        LocalDate borrowDate,
        LocalDate dueDate,
        LocalDate returnDate
) {}