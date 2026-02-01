package cz.cvut.fel.ear.dao;

import cz.cvut.fel.ear.model.Book;
import cz.cvut.fel.ear.model.Order;
import cz.cvut.fel.ear.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDao extends BaseDao<Order>{
    public OrderDao() {
        super(Order.class);
    }

    public List<Order> findByUser(User user) {
        return em.createQuery(
                        "SELECT o FROM Order o WHERE o.user = :user ORDER BY o.borrowDate DESC",
                        Order.class)
                .setParameter("user", user)
                .getResultList();
    }

    public List<Order> findActiveOrdersByUser(User user) {
        return em.createQuery(
                        "SELECT o FROM Order o WHERE o.user = :user AND o.returnDate IS NULL",
                        Order.class)
                .setParameter("user", user)
                .getResultList();
    }

    public List<Order> findByBook(Book book) {
        return em.createQuery(
                        "SELECT o FROM Order o WHERE o.book = :book ORDER BY o.borrowDate DESC",
                        Order.class)
                .setParameter("book", book)
                .getResultList();
    }

    public List<Order> findActiveOrdersByBook(Book book) {
        return em.createQuery(
                        "SELECT o FROM Order o WHERE o.book = :book AND o.returnDate IS NULL ORDER BY o.borrowDate DESC",
                        Order.class)
                .setParameter("book", book)
                .getResultList();
    }

    public List<Order> findActiveOrders() {
        return em.createQuery(
                        "SELECT o FROM Order o WHERE o.returnDate IS NULL",
                        Order.class)
                .getResultList();
    }

    public List<Order> findOverdueOrders(){
        return em.createQuery(
                        "SELECT o FROM Order o WHERE o.dueDate < CURRENT_DATE AND o.returnDate is NULL", Order.class)
                .getResultList();
    }
}