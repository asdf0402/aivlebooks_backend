package me.book.aivlebooks.controller;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Likes;
import me.book.aivlebooks.service.LikesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class LikesApiController {
    private final LikesService likesService;

    @GetMapping("/likes_list/{userId}")
    public List<Likes> get_likes(@PathVariable String userId) {
        return likesService.get_likes(userId);
    }

    @PostMapping("/likes_list/{userId}/{bookId}")
    public Likes create_likes(@PathVariable String userId, @PathVariable Long bookId) {
        return likesService.create_likes(userId, bookId);
    }

    @DeleteMapping("/likes_list/{userId}/{bookId}")
    public ResponseEntity<Void> delete_likes(@PathVariable String userId, @PathVariable Long bookId) {
        likesService.delete_likes(userId, bookId);
        return ResponseEntity.noContent().build();
    }
}
