package me.book.aivlebooks.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.User;
import me.book.aivlebooks.dto.AddUserRequest;
import me.book.aivlebooks.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserApiController {
    private final UserService userService;

    public record SignupResponse(String username) {}
    public record UserResponse(String username) {}

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody AddUserRequest dto) {
        String username = userService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new SignupResponse(username));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(new UserResponse(user.getUsername()));
    }
}
