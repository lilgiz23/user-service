
package org.example.service;

import org.example.entity.User;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_shouldReturnUser() {

        User user = new User("Иван", "ivan@mail.com", 30);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertEquals(user, result);
        verify(userRepository).findById(1L);
    }

    @Test
    void getAllUsers_shouldReturnAllUsers() {

        User user1 = new User("Иван", "ivan@mail.com", 30);
        User user2 = new User("Анна", "anna@mail.com", 25);

        List<User> users = List.of(user1, user2);

        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals(users, result);
        verify(userRepository).findAll();
    }

    @Test
    void createUser_shouldSaveUser() {

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser("Иван", "ivan@mail.com", 30);

        assertEquals("Иван", result.getName());
        assertEquals("ivan@mail.com", result.getEmail());
        assertEquals(30, result.getAge());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUser_shouldCallRepositorySave() {

        User user = new User("Иван", "ivan@mail.com", 30);

        userService.updateUser(user);

        verify(userRepository).save(user);
    }

    @Test
    void deleteUser_shouldCallRepositoryDelete() {

        Long userId = 1L;

        userService.deleteUser(userId);

        verify(userRepository).deleteById(userId);
    }
}
