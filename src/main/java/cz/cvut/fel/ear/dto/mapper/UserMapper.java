package cz.cvut.fel.ear.dto.mapper;

import cz.cvut.fel.ear.dto.UserDto;
import cz.cvut.fel.ear.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().toString()
        );
    }
}