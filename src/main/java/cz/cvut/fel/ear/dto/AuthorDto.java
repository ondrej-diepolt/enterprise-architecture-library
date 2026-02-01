package cz.cvut.fel.ear.dto;

import java.util.List;

public record AuthorDto(
        Integer id,
        String firstName,
        String lastName,
        List<String> books
) {}