
package org.example.controller;

import org.example.entity.User;
import org.example.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    // Получение всех пользователей
    @Test
    void getAllUsers() throws Exception {

        User user = new User("Иван", "ivan@mail.com", 25);

        when(userService.getAllUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Иван"))
                .andExpect(jsonPath("$[0].email").value("ivan@mail.com"))
                .andExpect(jsonPath("$[0].age").value(25));
    }

    // Создание пользователя
    @Test
    void createUser() throws Exception {

        User user = new User("Анна", "anna@mail.com", 30);

        when(userService.createUser("Анна", "anna@mail.com", 30))
                .thenReturn(user);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Анна",
                                    "email": "anna@mail.com",
                                    "age": 30
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Анна"))
                .andExpect(jsonPath("$.email").value("anna@mail.com"))
                .andExpect(jsonPath("$.age").value(30));
    }

    // Получение пользователя по ID
    @Test
    void getUserById() throws Exception {

        User user = new User("Иван", "ivan@mail.com", 25);

        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));
    }

    // Обновление пользователя
    @Test
    void updateUser() throws Exception {

        User user = new User("Пётр", "petr@mail.com", 35);

        when(userService.getUserById(1L)).thenReturn(user);
        when(userService.updateUser(user)).thenReturn(user);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Пётр",
                                    "email": "petr@mail.com",
                                    "age": 35
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Пётр"))
                .andExpect(jsonPath("$.age").value(35));
    }

    // Удаление пользователя
    @Test
    void deleteUser() throws Exception {

        User user = new User("Иван", "ivan@mail.com", 25);

        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    // Пользователь не найден
    @Test
    void getUserByIdNotFound() throws Exception {

        when(userService.getUserById(100L)).thenReturn(null);

        mockMvc.perform(get("/api/users/100"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Пользователь с ID 100 не найден"));
    }
}
