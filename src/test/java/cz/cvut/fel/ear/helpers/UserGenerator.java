package cz.cvut.fel.ear.helpers;

import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.model.Role;

import java.util.ArrayList;
import java.util.List;

public class UserGenerator {

    public static User generateUser(int index, Role role) {
        User user = new User();
        user.setUsername("user" + index);
        user.setEmail("email" + index + "@example.com");
        user.setPassword("password" + index);
        user.setRole(role);
        user.setComments(new ArrayList<>());
        return user;
    }

    public static List<User> generateMembers(int count) {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            users.add(generateUser(i, Role.ROLE_MEMBER));
        }
        return users;
    }
}
