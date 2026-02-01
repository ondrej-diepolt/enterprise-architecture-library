package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dto.UserCreationDto;
import cz.cvut.fel.ear.environment.Environment;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.helpers.GenericHelper;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.rest.handler.RestExceptionHandler;
import cz.cvut.fel.ear.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;


import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private UserController userController;

    @Autowired
    private UserService userService;

    private MockMvc mockMvc;
    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).setControllerAdvice(new RestExceptionHandler()).build();
        UserCreationDto dto = new UserCreationDto("testuser", "test@test.cz", "Test", "User", "password");

        user = userService.createUser(dto);
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void getUsersReturnsList() throws Exception {
        mockMvc.perform(get("/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username").value(user.getUsername()));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void getUsersForbiddenForMember() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void promoteUserToAdmin() throws Exception {
        mockMvc.perform(put("/users/" + user.getId()+"/promote"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"));
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_ADMIN)
    void deleteUserRemovesUser() throws Exception {
        mockMvc.perform(delete("/users/" + user.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void registerCreatesUser() throws Exception {
        UserCreationDto dto = new UserCreationDto("newUser", "new@test.cz", "b", "c", "d");

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("newUser"))
                .andExpect(jsonPath("$.email").value("new@test.cz"));
    }

    @Test
    void updateUserUpdatesOwnProfile() throws Exception {
        Environment.setCurrentUser(user);

        UserController.UserUpdateRequest request = new UserController.UserUpdateRequest(
                "Updated",
                "Name",
                "updated@test.cz",
                "updated_pass"
        );

        mockMvc.perform(put("/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.email").value("updated@test.cz"));
    }

    @Test
    void terminateDeletesCurrentUser() throws Exception {
        Environment.setCurrentUser(user);
        mockMvc.perform(delete("/terminate"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users")
                        .with(request -> {
                            request.setUserPrincipal(null);
                            return request;
                        }))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateUserUnauthenticated() throws Exception {
        UserController.UserUpdateRequest request = new UserController.UserUpdateRequest(
                "X", "Y", "x@y.cz", "pass"
        );

        mockMvc.perform(put("/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void terminateUnauthenticated() throws Exception {
        mockMvc.perform(delete("/terminate"))
                .andExpect(status().isUnauthorized());
    }
}
