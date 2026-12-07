package me.book.aivlebooks.config;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.User;
import me.book.aivlebooks.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String GUEST_ID = "guest";

    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        // 이미 있으면 다시 넣지 않음
        if (!userRepository.existsById(GUEST_ID)) {
            userRepository.save(new User(GUEST_ID));
        }
    }
}
