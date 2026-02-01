package cz.cvut.fel.ear.dto.mapper;

import cz.cvut.fel.ear.dto.OrderDto;
import cz.cvut.fel.ear.model.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {
    public OrderDto toDto(Order order) {
        if (order == null) {
            return null;
        }
        return new OrderDto(
                order.getId(),
                order.getUser()==null? null: order.getUser().getUsername(),
                order.getBook()==null? null: order.getBook().getTitle(),
                order.getBorrowDate(),
                order.getDueDate(),
                order.getReturnDate()
        );
    }
}