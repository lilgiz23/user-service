package org.example.service;

import org.example.entity.User;
import org.example.repository.UserRepository;
import org.example.event.UserEvent;
import org.example.kafka.KafkaProducerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final KafkaProducerService kafkaProducerService;

    public UserService(
            UserRepository userRepository,
            KafkaProducerService kafkaProducerService
    ) {
        this.userRepository = userRepository;
        this.kafkaProducerService = kafkaProducerService;
    }

    // CREATE
    public User createUser(String name, String email, int age) {
        User user = new User(name, email, age);

        User savedUser = userRepository.save(user);

        UserEvent event = new UserEvent("CREATE", savedUser.getEmail());
        kafkaProducerService.sendUserEvent(event);

        return savedUser;
    }

    // READ
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // UPDATE
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    // DELETE
    public void deleteUser(Long id) {
        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            return;
        }

        userRepository.deleteById(id);

        UserEvent event = new UserEvent("DELETE", user.getEmail());
        kafkaProducerService.sendUserEvent(event);
    }
}
