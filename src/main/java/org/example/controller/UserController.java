package org.example.controller;

import org.example.dto.UserDto;
import org.example.dto.UserMapper;
import org.example.entity.User;
import org.example.service.UserService;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Tag(name = "Пользователи", description = "API для управления пользователями")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Получить всех пользователей",
            description = "Возвращает список всех пользователей")
    @GetMapping
    public CollectionModel<EntityModel<UserDto>> getAllUsers() {

        List<EntityModel<UserDto>> users = userService.getAllUsers()
                .stream()
                .map(user -> EntityModel.of(
                        UserMapper.toDto(user),
                        linkTo(methodOn(UserController.class)
                                .getUserById(user.getId())).withSelfRel()
                ))
                .toList();

        return CollectionModel.of(
                users,
                linkTo(methodOn(UserController.class)
                        .getAllUsers()).withSelfRel()
        );
    }

    @Operation(summary = "Получить пользователя по ID",
            description = "Возвращает пользователя по указанному идентификатору")
    @GetMapping("/{id}")
    public EntityModel<UserDto> getUserById(@PathVariable Long id) {

        User user = userService.getUserById(id);

        if (user == null) {
            throw new UserNotFoundException(id);
        }

        UserDto userDto = UserMapper.toDto(user);

        return EntityModel.of(
                userDto,
                linkTo(methodOn(UserController.class)
                        .getUserById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class)
                        .getAllUsers()).withRel("all-users")
        );
    }

    @Operation(summary = "Создать пользователя",
            description = "Создаёт нового пользователя и возвращает его данные")
    @PostMapping
    public ResponseEntity<EntityModel<UserDto>> createUser(
            @RequestBody UserDto userDto) {

        User user = userService.createUser(
                userDto.getName(),
                userDto.getEmail(),
                userDto.getAge()
        );

        UserDto createdUserDto = UserMapper.toDto(user);

        Link selfLink = linkTo(methodOn(UserController.class)
                .getUserById(user.getId())).withSelfRel();

        EntityModel<UserDto> response = EntityModel.of(
                createdUserDto,
                selfLink,
                linkTo(methodOn(UserController.class)
                        .getAllUsers()).withRel("all-users")
        );

        return ResponseEntity
                .created(selfLink.toUri())
                .body(response);
    }

    @Operation(summary = "Обновить пользователя",
            description = "Обновляет данные существующего пользователя по его идентификатору")
    @PutMapping("/{id}")
    public EntityModel<UserDto> updateUser(
            @PathVariable Long id,
            @RequestBody UserDto userDto) {

        User existingUser = userService.getUserById(id);

        if (existingUser == null) {
            throw new UserNotFoundException(id);
        }

        existingUser.setName(userDto.getName());
        existingUser.setEmail(userDto.getEmail());
        existingUser.setAge(userDto.getAge());

        User updatedUser = userService.updateUser(existingUser);

        return EntityModel.of(
                UserMapper.toDto(updatedUser),
                linkTo(methodOn(UserController.class)
                        .getUserById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class)
                        .getAllUsers()).withRel("all-users")
        );
    }

    @Operation(summary = "Удалить пользователя",
            description = "Удаляет пользователя по указанному идентификатору")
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
