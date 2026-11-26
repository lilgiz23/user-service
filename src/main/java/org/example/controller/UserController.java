package org.example.controller;

import org.example.dto.UserDto;
import org.example.dto.UserMapper;
import org.example.entity.User;
import org.example.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Получить всех пользователей
    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers()
                .stream()
                .map(UserMapper::toDto)
                .toList();
    }

    // Получить пользователя по ID
    @GetMapping("/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);

        if (user == null) {
            throw new UserNotFoundException(id);
        }

        return UserMapper.toDto(user);
    }

    // Создать пользователя
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUser(@RequestBody UserDto userDto) {
        User user = userService.createUser(
                userDto.getName(),
                userDto.getEmail(),
                userDto.getAge()
        );

        return UserMapper.toDto(user);
    }

    // Обновить пользователя
    @PutMapping("/{id}")
    public UserDto updateUser(
            @PathVariable Long id,
            @RequestBody UserDto userDto
    ) {
        User existingUser = userService.getUserById(id);

        if (existingUser == null) {
            throw new UserNotFoundException(id);
        }

        existingUser.setName(userDto.getName());
        existingUser.setEmail(userDto.getEmail());
        existingUser.setAge(userDto.getAge());

        User updatedUser = userService.updateUser(existingUser);

        return UserMapper.toDto(updatedUser);
    }

    // Удалить пользователя
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        User user = userService.getUserById(id);

        if (user == null) {
            throw new UserNotFoundException(id);
        }

        userService.deleteUser(id);
    }
}
