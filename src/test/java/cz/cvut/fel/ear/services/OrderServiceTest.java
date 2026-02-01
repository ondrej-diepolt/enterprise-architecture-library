package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.Main;
import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dao.OrderDao;
import cz.cvut.fel.ear.dao.UserDao;
import cz.cvut.fel.ear.environment.Environment;
import cz.cvut.fel.ear.environment.WithCustomMockUser;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.helpers.BookGenerator;
import cz.cvut.fel.ear.helpers.UserGenerator;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Order;
import cz.cvut.fel.ear.model.Role;
import cz.cvut.fel.ear.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
@ComponentScan(basePackageClasses = Main.class)
@ActiveProfiles("test")
class OrderServiceTest {

    @Autowired
    private OrderDao orderDao;
    @Autowired
    private BookDao bookDao;
    @Autowired
    private OrderService orderService;
    @Autowired
    private UserDao userDao;

    private User user;
    private Book book;

    @BeforeEach
    void setUp() {
        book = BookGenerator.generateBook(0);
        user = UserGenerator.generateUser(1, Role.ROLE_MEMBER);
        bookDao.persist(book);
        userDao.persist(user);
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void borrowBookSuccess() {
        Order result = orderService.borrowBook(book, 14);
        orderDao.persist(result);

        assertNotNull(result);
        assertEquals(book, result.getBook());
        assertEquals(9, book.getAvailableCopies());
    }

    @Test
    @WithCustomMockUser(role = Role.ROLE_MEMBER)
    void borrowBookWhenNotAvailable() {
        book.setAvailableCopies(0);
        bookDao.update(book);

        assertThrows(InvalidArgumentException.class, () -> orderService.borrowBook(book, 14));
    }

    @Test
    void borrowBookWhenUserHasMaxOrders() {
        Environment.setCurrentUser(user);
        List<Order> activeOrders = new ArrayList<>();
        List<Book> books = BookGenerator.generateBooks(5);
        for (int i = 0; i < 5; i++) {
            Book b = books.get(i);

            activeOrders.add(new Order(user, b, LocalDate.now(), LocalDate.now().plusDays(14)));
        }
        bookDao.persist(books);
        orderDao.persist(activeOrders);

        assertThrows(InvalidArgumentException.class, () -> orderService.borrowBook(book, 14));
    }

    @Test
    void borrowBookWhenUserHasOverdueBook() {
        Environment.setCurrentUser(user);
        Book overdueBook = BookGenerator.generateBook(2);
        bookDao.persist(overdueBook);

        Order overdueOrder = new Order(user, overdueBook, LocalDate.now().minusDays(20), LocalDate.now().minusDays(5));
        orderDao.persist(overdueOrder);

        assertThrows(InvalidArgumentException.class, () -> orderService.borrowBook(book, 14));
    }

    @Test
    void returnBookSuccess() {
        Environment.setCurrentUser(user);
        book.setAvailableCopies(3);
        bookDao.update(book);

        Order order = new Order(user, book, LocalDate.now().minusDays(10), LocalDate.now().plusDays(4));
        order.setReturnDate(null);
        orderDao.persist(order);

        orderService.returnBook(order);

        assertNotNull(order.getReturnDate());
        assertEquals(4, book.getAvailableCopies());
    }

    @Test
    void extendBorrowingSuccess() {
        Environment.setCurrentUser(user);
        Order order = new Order(user, book, LocalDate.now(), LocalDate.now().plusDays(14));
        LocalDate originalDueDate = order.getDueDate();
        orderDao.persist(order);

        orderService.extendBorrowing(order, 7);

        assertEquals(originalDueDate.plusDays(7), order.getDueDate());
    }

    @Test
    void extendBorrowingOverMax() {
        Environment.setCurrentUser(user);
        Order order = new Order(user, book, LocalDate.now(), LocalDate.now().plusDays(14));
        orderDao.persist(order);

        assertThrows(InvalidArgumentException.class, () -> orderService.extendBorrowing(order, 50));
    }

    @Test
    void getOrdersMemberOnlySeesOwnOrders(){
        User user2 = UserGenerator.generateUser(2, Role.ROLE_MEMBER);
        userDao.persist(user2);
        Environment.setCurrentUser(user);
        Order order = new Order(user, book, LocalDate.now(), LocalDate.now().plusDays(14));
        Order order2 = new Order(user2, book, LocalDate.now(), LocalDate.now().plusDays(14));

        orderDao.persist(order);
        orderDao.persist(order2);

        for(Order o: orderService.getOrders()){
            assertEquals(o.getUser(), user);
        }
    }
}