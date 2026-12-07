package me.book.aivlebooks.controller;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Likes;
import me.book.aivlebooks.service.LikesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
public class LikesApiController {
    private final LikesService likesService;

    @GetMapping("/likes_list")
    public List<Likes> get_likes(@RequestParam String user_id) {
        return likesService.get_likes(user_id);
    }

    @PostMapping("/likes_list/{book_id}")
    public Likes create_likes(@RequestParam String user_id, @PathVariable UUID book_id) {
        return likesService.create_likes(user_id, book_id);
    }

    @DeleteMapping("/likes_list/{book_id}")
    public ResponseEntity<Void> delete_likes(@RequestParam String user_id, @PathVariable UUID book_id) {
        likesService.delete_likes(user_id, book_id);
        return ResponseEntity.noContent().build();
    }
}
