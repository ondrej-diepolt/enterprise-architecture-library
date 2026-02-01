package cz.cvut.fel.ear.rest;

import cz.cvut.fel.ear.dto.CommentDto;
import cz.cvut.fel.ear.dto.OrderDto;
import cz.cvut.fel.ear.dto.UserCreationDto;
import cz.cvut.fel.ear.dto.UserDto;
import cz.cvut.fel.ear.dto.mapper.CommentMapper;
import cz.cvut.fel.ear.dto.mapper.OrderMapper;
import cz.cvut.fel.ear.dto.mapper.UserMapper;
import cz.cvut.fel.ear.exception.InvalidArgumentException;
import cz.cvut.fel.ear.model.User;
import cz.cvut.fel.ear.security.SecurityUtils;
import cz.cvut.fel.ear.services.CommentService;
import cz.cvut.fel.ear.services.OrderService;
import cz.cvut.fel.ear.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;
    private final CommentService commentService;
    private final CommentMapper commentMapper;
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public record UserUpdateRequest(String firstName, String lastName , String email, String password) {}

    @Autowired
    public UserController(UserService userService, UserMapper userMapper, CommentService commentService, CommentMapper commentMapper, OrderService orderService, OrderMapper orderMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.commentService = commentService;
        this.commentMapper = commentMapper;
        this.orderService = orderService;
        this.orderMapper = orderMapper;

    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/users",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserDto> getUsers() {
        return userService.getAllUsers().stream().map(userMapper::toDto).collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/users/{userId}/comments",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CommentDto> getComments(@PathVariable("userId") Integer userId){
        if (userId == null) throw new InvalidArgumentException("UserId cannot be null");
        return commentService.findCommentsByUser(userId).stream()
                .map(commentMapper::toDto).toList();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/users/{userId}/orders",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getOrders(@PathVariable("userId") Integer userId){
        if (userId == null) throw new InvalidArgumentException("UserId cannot be null");
        User user = userService.findUser(userId);
        return orderService.getUserOrders(user).stream()
                .map(orderMapper::toDto).toList();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping(value = "/users/{userId}/orders/active",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getActiveOrders(@PathVariable("userId") Integer userId){
        if (userId == null) throw new InvalidArgumentException("UserId cannot be null");
        User user = userService.findUser(userId);
        return orderService.getUserActiveOrders(user).stream()
                .map(orderMapper::toDto).toList();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping(value = "/users/{userId}/promote",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto promoteUser(@PathVariable("userId") Integer userId) {
        if (userId == null) throw new InvalidArgumentException("UserId cannot be null");

        User user = userService.promoteToAdmin(userId);
        return userMapper.toDto(user);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping(value = "/users/{userId}")
    public void deleteUser(@PathVariable("userId") Integer userId) {
        if (userId == null) throw new InvalidArgumentException("UserId cannot be null");
        userService.deleteUser(userId);
    }

    @PostMapping(value = "/register",
                produces = MediaType.APPLICATION_JSON_VALUE,
                consumes = MediaType.APPLICATION_JSON_VALUE)
    public UserDto createUser(@RequestBody UserCreationDto userDto) {
        return userMapper.toDto(userService.createUser(userDto));
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping(value = "/terminate")
    public void deleteAccount(){
        User user = SecurityUtils.getCurrentUser();
        userService.deleteUser(user.getId());
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping(value = "/update",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto updateUser(@RequestBody UserUpdateRequest request) {
        User user = SecurityUtils.getCurrentUser();
        if (request == null) throw new InvalidArgumentException("Data cannot be null");

        User updatedUser = userService.updateUser(user.getId(), request.firstName(), request.lastName(), request.email(), request.password());
        return userMapper.toDto(updatedUser);
    }
}
