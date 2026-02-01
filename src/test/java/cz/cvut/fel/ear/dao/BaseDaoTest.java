package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.config.SecurityConfig;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(UserDao.class)
@ActiveProfiles("test")
class BaseDaoTest {

    @Autowired
    private UserDao userDao;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = UserGenerator.generateUser(1, Role.ROLE_MEMBER);
        user2 = UserGenerator.generateUser(2, Role.ROLE_ADMIN);

        userDao.persist(user1);
        userDao.persist(user2);
    }

    @Test
    void find_shouldReturnUserById() {
        User found = userDao.find(user1.getId());
        assertNotNull(found);
        assertEquals(user1.getUsername(), found.getUsername());
    }

    @Test
    void findAll_shouldReturnAllUsers() {
        List<User> users = userDao.findAll();
        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(u -> u.getUsername().equals(user1.getUsername())));
        assertTrue(users.stream().anyMatch(u -> u.getUsername().equals(user2.getUsername())));
    }

    @Test
    void update_shouldChangeUserFields() {
        user1.setEmail("newemail@example.com");
        userDao.update(user1);

        User updated = userDao.find(user1.getId());
        assertEquals("newemail@example.com", updated.getEmail());
    }

    @Test
    void remove_shouldDeleteUser() {
        userDao.remove(user2);
        assertNull(userDao.find(user2.getId()));
        assertEquals(1, userDao.findAll().size());
    }

    @Test
    void exists_shouldReturnTrueIfUserExists() {
        assertTrue(userDao.exists(user1.getId()));
        assertFalse(userDao.exists(9999));
    }
}
