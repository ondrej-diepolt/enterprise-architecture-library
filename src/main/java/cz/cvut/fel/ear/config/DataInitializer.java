package cz.cvut.fel.ear.config;

import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final UserDao userDao;

    @Autowired
    public DataInitializer(PasswordEncoder passwordEncoder, UserDao userDao) {
        this.passwordEncoder = passwordEncoder;
        this.userDao = userDao;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        createAdminIfNotFound();
        createMemberIfNotFound();
    }

    private void createAdminIfNotFound() {
        if (userDao.findByUsername("admin") == null) {
            User user = new User();
            user.setUsername("admin");
            user.setFirstName("admin");
            user.setLastName("admin");
            user.setEmail("admin");
            user.setPassword(passwordEncoder.encode("admin"));
            user.setRole(Role.ROLE_ADMIN);

            userDao.persist(user);
        }
    }
    private void createMemberIfNotFound() {
        if (userDao.findByUsername("member") == null) {
            User user = new User();
            user.setUsername("member");
            user.setFirstName("member");
            user.setLastName("member");
            user.setEmail("member");
            user.setPassword(passwordEncoder.encode("member"));
            user.setRole(Role.ROLE_MEMBER);

            userDao.persist(user);
        }
    }
}