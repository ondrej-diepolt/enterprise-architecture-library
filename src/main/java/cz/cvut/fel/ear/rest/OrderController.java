package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.dto.OrderDto;
import cz.cvut.fel.ear.dto.mapper.OrderMapper;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.exception.NotFoundException;
import cz.cvut.fel.ear.model.Order;
import cz.cvut.fel.ear.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;
    public record ExtendRequest(Integer days) {}

    @Autowired
    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }
    @PreAuthorize("isAuthenticated()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getOrders() {
        return orderService.getOrders().stream().map(orderMapper::toDto).collect(Collectors.toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(value = "/active",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getActiveOrders() {
        return orderService.getActiveOrders().stream().map(orderMapper::toDto).collect(Collectors.toList());
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping(value = "/{orderId}/return",
                produces =  MediaType.APPLICATION_JSON_VALUE)
    public OrderDto returnBook(@PathVariable("orderId")  Integer orderId) {
        if (orderId == null) throw new InvalidArgumentException("OrderId cannot be null");
        Order order = orderService.findById(orderId);
        if (order == null) {
            throw new NotFoundException("Order not found");
        }
        return orderMapper.toDto(orderService.returnBook(order));
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping(value = "/{orderId}/extend",
                produces =  MediaType.APPLICATION_JSON_VALUE,
                consumes = MediaType.APPLICATION_JSON_VALUE)
    public OrderDto extendOrder(@PathVariable("orderId")  Integer orderId,  @RequestBody  ExtendRequest request) {
        if (orderId == null) throw new InvalidArgumentException("OrderId cannot be null");
        if (request == null || request.days() == null) throw new InvalidArgumentException("Days cannot be null");
        Order order = orderService.findById(orderId);
        if (order == null) {
            throw new NotFoundException("Order not found");
        }
        return orderMapper.toDto(orderService.extendBorrowing(order, request.days()));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/overdue",
                produces =  MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getOverdueOrders() {
        return orderService.overdueOrders().stream().map(orderMapper::toDto).collect(Collectors.toList());
    }
}
