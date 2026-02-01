package cz.cvut.fel.ear.dto;

public record UserCreationDto(
        String username,
        String email,
        String firstName,
        String lastName,
        String password
) {
}