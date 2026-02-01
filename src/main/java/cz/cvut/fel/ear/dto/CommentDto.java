package cz.cvut.fel.ear.dto;

import java.time.LocalDateTime;

public record CommentDto(
        Integer id,
        String username,
        String Book,
        LocalDateTime createdAt,
        String text
) {}
