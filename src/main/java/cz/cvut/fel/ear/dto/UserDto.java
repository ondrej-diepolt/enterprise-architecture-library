package cz.cvut.fel.ear.dto;

public record UserDto(
        Integer id,
        String username,
        String email,
        String firstName,
        String lastName,
        String role
) {}