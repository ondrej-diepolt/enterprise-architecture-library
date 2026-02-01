package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dao.OrderDao;
import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.environment.Environment;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.helpers.GenericHelper;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Order;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.rest.OrderController.ExtendRequest;
import cz.cvut.fel.ear.rest.handler.RestExceptionHandler;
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

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class OrderControllerTest {

    @Autowired
    private OrderController orderController;

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private BookDao bookDao;

    private MockMvc mockMvc;
    private User user;
    private Order order;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(orderController)
                .setControllerAdvice(new RestExceptionHandler())
                .build();

        Book book = BookGenerator.generateBook(1);
        bookDao.persist(book);

        user = UserGenerator.generateUser(1, Role.ROLE_MEMBER);
        userDao.persist(user);

        order = new Order(user, book, LocalDate.now(), LocalDate.now().plusDays(5));
        orderDao.persist(order);
    }


    @Test
    void getOrdersReturnsList() throws Exception {
        Environment.setCurrentUser(user);
        mockMvc.perform(get("/orders").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(order.getId()));
    }

    @Test
    void getActiveOrdersReturnsList() throws Exception {
        Environment.setCurrentUser(user);
        mockMvc.perform(get("/orders/active").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(order.getId()));
    }

    @Test
    void returnBookWorks() throws Exception {
        Environment.setCurrentUser(user);
        mockMvc.perform(put("/orders/" + order.getId() + "/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));
    }

    @Test
    void extendOrderWorks() throws Exception {
        Environment.setCurrentUser(user);
        ExtendRequest request = new ExtendRequest(3);

        mockMvc.perform(put("/orders/" + order.getId() + "/extend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GenericHelper.toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));
    }

    @Test
    void unauthenticatedAccessReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/orders/active"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/orders/" + order.getId() + "/return"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/orders/" + order.getId() + "/extend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"days\":3}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getOverdueOrdersAsAdmin() throws Exception {
        order.setDueDate(LocalDate.now().minusDays(5));
        orderDao.update(order);
        Environment.setCurrentUser(UserGenerator.generateUser(1, Role.ROLE_ADMIN));
        mockMvc.perform(get("/orders/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(order.getId()));
    }
}
