package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.dto.UserCreationDto;
import cz.cvut.fel.ear.environment.Environment;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.exception.AuthorizationException;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class UserServiceTest {

    @Autowired
    private UserDao userDao;

    @Autowired
    private UserService userService;

    private User admin;
    private User member;

    @BeforeEach
    void setUp() {
        admin = UserGenerator.generateUser(1, Role.ROLE_ADMIN);
        member = UserGenerator.generateUser(2, Role.ROLE_MEMBER);

        userDao.persist(admin);
        userDao.persist(member);
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void adminCanDeleteAnyUser() {
        userService.deleteUser(member.getId());
        assertFalse(userDao.exists(member.getId()));
    }

    @Test
    void userCanDeleteSelf() {
        Environment.setCurrentUser(member);

        userService.deleteUser(member.getId());
        assertFalse(userDao.exists(member.getId()));
    }

    @Test
    void userCannotDeleteOtherUser() {
        Environment.setCurrentUser(member);
        assertThrows(AuthorizationException.class,
                () -> userService.deleteUser(admin.getId()));

        assertTrue(userDao.exists(admin.getId()));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void adminCannodDeleteAdmin(){
        assertThrows(AuthorizationException.class, ()  -> userService.deleteUser(admin.getId()));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void deleteUser_ThrowsNotFound_WhenIdDoesNotExist() {
        assertThrows(NotFoundException.class,
                () -> userService.deleteUser(9999));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void deleteUser_ThrowsNullArgument_WhenIdIsNull() {
        assertThrows(InvalidArgumentException.class, () -> userService.deleteUser(null));
    }

    @Test
    void findUserSuccessfully() {
        User found = userService.findUser(admin.getId());
        assertEquals(admin.getUsername(), found.getUsername());
    }

    @Test
    void findUserNotFound() {
        assertThrows(NotFoundException.class, () -> userService.findUser(9999));
    }

    @Test
    void getAllUsersSuccessfully() {
        List<User> users = userService.getAllUsers();
        assertEquals(2, users.size());
    }

    @Test
    void findByUsername_ReturnsUser_WhenExists() {
        User found = userService.findByUsername(admin.getUsername());
        assertEquals(admin.getId(), found.getId());
    }

    @Test
    void findByUsername_ThrowsNotFound_WhenDoesNotExist() {
        assertThrows(NotFoundException.class, () -> userService.findByUsername("nonexistent"));
    }

    @Test
    void createUser_Successfully() {
        UserCreationDto dto = new UserCreationDto("uniqueUser", "unique@email.com", "User", "last", "password");

        User created = userService.createUser(dto);

        assertNotNull(created.getId());
        assertEquals("uniqueUser", created.getUsername());
        assertTrue(userDao.exists(created.getId()));
    }
    @Test
    void createUser_ThrowsNullPointer_WhenDtoIsNull() {
        assertThrows(NullPointerException.class, () -> userService.createUser(null));
    }

    @Test
    void createUser_ThrowsInvalidArgument_WhenUsernameExists() {
        UserCreationDto dto = new UserCreationDto(admin.getUsername(), "unique@email.com", "First", "last", "pass");

        assertThrows(InvalidArgumentException.class, () -> userService.createUser(dto));
    }

    @Test
    void createUser_ThrowsInvalidArgument_WhenEmailExists() {
        UserCreationDto dto = new UserCreationDto("uniqueUser", admin.getEmail(), "First", "Last", "pass");

        assertThrows(InvalidArgumentException.class, () -> userService.createUser(dto));
    }


    @Test
    void updateUser_UserCanUpdateSelf() {
        Environment.setCurrentUser(member);
        userService.updateUser(member.getId(), "update", "", "", "");

        User updated = userDao.find(member.getId());
        assertEquals("update", updated.getFirstName());
        assertEquals(member.getLastName(), updated.getLastName());
    }

    @Test
    void updateUser_ThrowsAuthorization_WhenUserUpdatesOther() {
        Environment.setCurrentUser(member);
        assertThrows(AuthorizationException.class, () ->
                userService.updateUser(admin.getId(), "", "", "", "")
        );
    }

    @Test
    void updateUser_ThrowsInvalidArgument_WhenEmailTaken() {
        Environment.setCurrentUser(member);
        assertThrows(InvalidArgumentException.class, () ->
                userService.updateUser(member.getId(), "", "", admin.getEmail(), "")
        );
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void promoteToAdmin_Success_WhenUserIsAdmin() {
        userService.promoteToAdmin(member.getId());

        User promoted = userDao.find(member.getId());
        assertEquals(Role.ROLE_ADMIN, promoted.getRole());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void promoteToAdmin_ThrowsAccessDenied_WhenUserIsNotAdmin() {
        assertThrows(AccessDeniedException.class, () ->
                userService.promoteToAdmin(member.getId())
        );
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void promoteToAdmin_ThrowsNotFound_WhenUserDoesNotExist() {
        assertThrows(NotFoundException.class, () ->
                userService.promoteToAdmin(9999)
        );
    }
}