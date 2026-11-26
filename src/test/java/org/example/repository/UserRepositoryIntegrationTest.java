
package org.example.repository;

import org.example.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("test_db")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void save_shouldSaveUser() {
        User user = new User("Иван", "ivan@mail.com", 25);

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());

        Optional<User> foundUser =
                userRepository.findById(savedUser.getId());

        assertTrue(foundUser.isPresent());
        assertEquals("Иван", foundUser.get().getName());
        assertEquals("ivan@mail.com", foundUser.get().getEmail());
        assertEquals(25, foundUser.get().getAge());
    }

    @Test
    void findAll_shouldReturnUsers() {
        userRepository.save(new User("Анна", "anna@mail.com", 22));
        userRepository.save(new User("Олег", "oleg@mail.com", 30));

        List<User> users = userRepository.findAll();

        assertEquals(2, users.size());
    }

    @Test
    void update_shouldUpdateUser() {
        User user = new User("Пётр", "petr@mail.com", 28);
        User savedUser = userRepository.save(user);

        savedUser.setName("Пётр Иванов");
        savedUser.setAge(29);

        userRepository.save(savedUser);

        User updatedUser = userRepository.findById(savedUser.getId())
                .orElse(null);

        assertNotNull(updatedUser);
        assertEquals("Пётр Иванов", updatedUser.getName());
        assertEquals(29, updatedUser.getAge());
    }

    @Test
    void delete_shouldDeleteUser() {
        User user = new User("Мария", "maria@mail.com", 27);
        User savedUser = userRepository.save(user);

        Long userId = savedUser.getId();

        userRepository.deleteById(userId);

        Optional<User> deletedUser = userRepository.findById(userId);

        assertTrue(deletedUser.isEmpty());
    }
}
