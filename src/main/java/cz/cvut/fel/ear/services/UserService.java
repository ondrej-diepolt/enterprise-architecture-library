package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.dto.UserCreationDto;
import cz.cvut.fel.ear.exception.AuthorizationException;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao; this.passwordEncoder = passwordEncoder;
    }

    public User findUser(Integer userId) {
        if (userId == null) throw new InvalidArgumentException("User id cannot be null");
        User user = userDao.find(userId);
        if (user == null) throw new NotFoundException("User with id " + userId + " not found.");
        return user;
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public User createUser(UserCreationDto userDto) {
        if (userDto==null){
            throw new NullPointerException("UserCreationDto cannot be null.");
        }

        if (userDao.findByUsername(userDto.username()) != null) {
            throw new InvalidArgumentException("Username already exists");
        }
        if (userDao.findByEmail(userDto.email()) != null) {
            throw new InvalidArgumentException("Email already exists");
        }

        User user = new User();
        user.setRole(Role.ROLE_MEMBER);
        user.setUsername(userDto.username());
        user.setFirstName(userDto.firstName());
        user.setLastName(userDto.lastName());
        user.setEmail(userDto.email());
        user.setPassword(passwordEncoder.encode(userDto.password()));
        userDao.persist(user);
        return user;
    }

    @PreAuthorize("isAuthenticated()")
    public User updateUser(Integer userId, String firstName, String lastName, String email, String password) {
        if (userId == null) throw new InvalidArgumentException("User ID cannot be null.");

        User userToUpdate = findUser(userId);
        User currentUser = SecurityUtils.getCurrentUser();

        if (!currentUser.getId().equals(userId)) {
            throw new AuthorizationException("You can only update your own profile.");
        }

        if (firstName != null) userToUpdate.setFirstName(firstName);
        if (lastName != null) userToUpdate.setLastName(lastName);
        if (email != null) {
            if (userDao.findByEmail(email) != null) {
                throw new InvalidArgumentException("Email already exists");
            }
            userToUpdate.setEmail(email);
        }
        if (password != null) {userToUpdate.setPassword(passwordEncoder.encode(password));}


        return userDao.update(userToUpdate);
    }
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public User promoteToAdmin(Integer userId) {
        if (userId == null) throw new InvalidArgumentException("User ID cannot be null");

        User user = userDao.find(userId);
        if (user == null) {
            throw new NotFoundException("User with id " + userId + " not found.");
        }
        if (user.isAdmin()) throw new InvalidArgumentException("You cannot promote already promoted user");
        user.setRole(Role.ROLE_ADMIN);
        userDao.update(user);
        return user;
    }


    @PreAuthorize("isAuthenticated()")
    public void deleteUser(Integer userIdToDelete) {
        if (userIdToDelete == null) {
            throw new InvalidArgumentException("User ID to delete cannot be null.");
        }

        User currentUser = SecurityUtils.getCurrentUser();
        User userToDelete = userDao.find(userIdToDelete);

        if (userToDelete == null) {
            throw new NotFoundException("User with id " + userIdToDelete + " not found.");
        }
        if (!currentUser.isAdmin() && !currentUser.getId().equals(userIdToDelete)) {
            throw new AuthorizationException("You are not allowed to delete this user.");
        }
        if (currentUser.isAdmin() && userToDelete.isAdmin() && !currentUser.getId().equals(userIdToDelete)) {
            throw new AuthorizationException("You are not allowed to delete this user.");
        }

        userDao.remove(userToDelete);
    }

    public User findByUsername(String username) {
        if (username == null) throw new InvalidArgumentException("Username cannot be null");
        User user = userDao.findByUsername(username);
        if (user == null) throw new NotFoundException("User with username " + username + " not found.");
        return user;
    }

}
