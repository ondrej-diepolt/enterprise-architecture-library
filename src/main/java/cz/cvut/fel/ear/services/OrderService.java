package cz.cvut.fel.ear.services;

import cz.cvut.fel.ear.dao.BookDao;
import cz.cvut.fel.ear.dao.OrderDao;
import cz.cvut.fel.ear.exception.AuthorizationException;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Order;
import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class OrderService {
    private final OrderDao orderDao;
    private final BookDao bookDao;
    private final int MAX_BORROW_DAYS = 30;

    @Autowired
    public OrderService(OrderDao orderDao, BookDao bookDao) {
        this.orderDao = orderDao;
        this.bookDao = bookDao;
    }

    public Order findById(Integer id) {
        if (id == null) {
            throw new InvalidArgumentException("ID cannot be null");
        }
        Order order = orderDao.find(id);
        if (order == null) {
            throw new NotFoundException("Order with id " + id + " not found");
        }
        return order;
    }


    @PreAuthorize("isAuthenticated()")
    public Order returnBook(Order order) {
        if (order == null) throw new InvalidArgumentException("Order cannot be null");

        User user = SecurityUtils.getCurrentUser();

        if (!order.getUser().getId().equals(user.getId())
                && !user.isAdmin()) {
            throw new AuthorizationException("Cannot return other user's order");
        }

        if (order.getReturnDate() != null) {
            throw new InvalidArgumentException("Book was already returned");
        }

        order.setReturnDate(LocalDate.now());
        orderDao.update(order);

        Book book = order.getBook();
        if (book != null) {
            book.increaseAvailableCopies();
            bookDao.update(book);
        }
        return order;
    }

    @PreAuthorize("isAuthenticated()")
    public Order borrowBook(Book book, int daysToReturn) {
        if (book == null) throw new InvalidArgumentException("Book cannot be null");

        User user = SecurityUtils.getCurrentUser();

        if (daysToReturn <= 0) {
            throw new InvalidArgumentException("Days cannot be less than zero");
        }

        if (!book.isAvailable()) {
            throw new InvalidArgumentException("Book is not available");
        }

        if (daysToReturn > MAX_BORROW_DAYS) {
            throw new InvalidArgumentException("Book can be borrowed for maximum 30 days");
        }

        List<Order> activeOrders = orderDao.findActiveOrdersByUser(user);

        if (activeOrders.size() >= 5) {
            throw new InvalidArgumentException("User has already reached the maximum number of active orders");
        }
        for (Order existingOrder : activeOrders) {
            if (existingOrder.getDueDate().isBefore(LocalDate.now())) {
                throw new InvalidArgumentException("User has at least one due date");
            }
        }

        Order order = new Order();
        order.setUser(user);
        order.setBook(book);
        order.setBorrowDate(LocalDate.now());
        order.setDueDate(LocalDate.now().plusDays(daysToReturn));

        book.decreaseAvailableCopies();
        bookDao.update(book);

        orderDao.persist(order);

        return order;
    }


    @PreAuthorize("isAuthenticated()")
    public Order extendBorrowing(Order order, int additionalDays) {
        if (order == null) throw new InvalidArgumentException("Order cannot be null");

        User user = SecurityUtils.getCurrentUser();

        if (!order.getUser().getId().equals(user.getId())) {
            throw new AuthorizationException("Cannot extend other user's order");
        }

        if (additionalDays <= 0) {
            throw new InvalidArgumentException("Days cannot be less than zero");
        }
        if (additionalDays > MAX_BORROW_DAYS) {
            throw new InvalidArgumentException("Maximum length to extend is " + MAX_BORROW_DAYS + " days");
        }

        if (order.getReturnDate() != null) {
            throw new InvalidArgumentException("Book was already returned");
        }

        order.setDueDate(order.getDueDate().plusDays(additionalDays));
        orderDao.update(order);
        return order;
    }
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<Order> getUserOrders(User user) {
        if (user == null) {
            throw new InvalidArgumentException("User cannot be null");
        }
        return orderDao.findByUser(user);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<Order> getUserActiveOrders(User user) {
        if (user == null) {
            throw new InvalidArgumentException("User cannot be null");
        }
        return orderDao.findActiveOrdersByUser(user);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public  List<Order> getBookOrders(Book book) {
        if (book == null) {
            throw new InvalidArgumentException("Book cannot be null");
        }
        return book.getOrders();
    }
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<Order> getBookActiveOrders(Book book) {
        if (book == null) {
            throw new InvalidArgumentException("Book cannot be null");
        }
        return orderDao.findActiveOrdersByBook(book);
    }

    @PostFilter("hasRole('ROLE_ADMIN') or filterObject.user?.username == authentication.name")
    public List<Order> getOrders() {
        return orderDao.findAll();
    }

    @PostFilter("hasRole('ROLE_ADMIN') or filterObject.user?.username == authentication.name")
    public List<Order> getActiveOrders() {
        return orderDao.findActiveOrders();
    }

    public List<Order> overdueOrders(){
        return orderDao.findOverdueOrders();
    }
}