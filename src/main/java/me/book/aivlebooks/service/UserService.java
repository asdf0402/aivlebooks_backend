package me.book.aivlebooks.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.User;
import me.book.aivlebooks.dto.AddUserRequest;
import me.book.aivlebooks.repository.UserRepository;
import me.book.aivlebooks.exception.DuplicateUsernameException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String save(AddUserRequest dto) {

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateUsernameException();
        }

        User user = new User();

        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        return userRepository.save(user).getUsername();
    }
}