package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.config.SecurityConfig;
import cz.cvut.fel.ear.helpers.*;
import cz.cvut.fel.ear.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import({OrderDao.class, UserDao.class, BookDao.class})
@ActiveProfiles("test")
class OrderDaoTest {

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private BookDao bookDao;

    private User user;
    private Book book;
    private Order order;

    @BeforeEach
    void setUp() {
        user = UserGenerator.generateUser(1, Role.ROLE_MEMBER);
        book = BookGenerator.generateBook(1);

        userDao.persist(user);
        bookDao.persist(book);

        order = new Order(user, book, LocalDate.now(), LocalDate.now().plusDays(14));
        orderDao.persist(order);
    }

    @Test
    void findByUser_shouldReturnOrders() {
        List<Order> orders = orderDao.findByUser(user);
        assertEquals(1, orders.size());
        assertTrue(orders.contains(order));
    }

    @Test
    void findByBook_shouldReturnOrders() {
        List<Order> orders = orderDao.findByBook(book);
        assertEquals(1, orders.size());
        assertTrue(orders.contains(order));
    }
    @Test
    void findActiveOrdersByBook_shouldReturnOnlyActiveOrders() {
        Order activeOrder = new Order(user, book, LocalDate.now(), LocalDate.now().plusDays(14));
        orderDao.persist(activeOrder);

        Order returnedOrder = new Order(user, book, LocalDate.now().minusDays(20), LocalDate.now().minusDays(5));
        returnedOrder.setReturnDate(LocalDate.now().minusDays(2));
        orderDao.persist(returnedOrder);

        List<Order> activeOrders = orderDao.findActiveOrdersByBook(book);

        // set up + test
        assertEquals(2, activeOrders.size());
        assertTrue(activeOrders.contains(order));       // BeforeEach
        assertTrue(activeOrders.contains(activeOrder)); // new order
    }

    @Test
    void findActiveOrders_shouldReturnOnlyActiveOrders() {
        Order activeOrder = new Order(user, book, LocalDate.now(), LocalDate.now().plusDays(14));
        orderDao.persist(activeOrder);

        Order returnedOrder = new Order(user, book, LocalDate.now().minusDays(20), LocalDate.now().minusDays(5));
        returnedOrder.setReturnDate(LocalDate.now().minusDays(2));
        orderDao.persist(returnedOrder);

        List<Order> activeOrders = orderDao.findActiveOrders();

        //setup + test
        assertEquals(2, activeOrders.size());
        assertTrue(activeOrders.contains(order));        // @BeforeEach order
        assertTrue(activeOrders.contains(activeOrder)); // new active order
        assertTrue(activeOrders.stream().noneMatch(o -> o.getReturnDate() != null)); // sanity check
    }

}
