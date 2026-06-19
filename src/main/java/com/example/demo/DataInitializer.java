package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        insertUserIfAbsent("raslen", "Osusu");
        insertUserIfAbsent("mariam", "Labubu");
    }

    private void insertUserIfAbsent(String username, String password) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            userRepository.save(user);
            System.out.println("Inserted user: " + username);
        } else {
            System.out.println("User already exists, skipping: " + username);
        }
    }
}
