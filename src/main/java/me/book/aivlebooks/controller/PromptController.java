package me.book.aivlebooks.controller;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Prompt;
import me.book.aivlebooks.domain.User;
import me.book.aivlebooks.service.PromptService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/prompts")
public class PromptController {

    private final PromptService promptService;

    // 1. 새 프롬프트 저장 (현재 로그인한 유저 ID를 서버에서 강제 세팅)
    // POST http://localhost:8080/prompts
    @PostMapping
    public ResponseEntity<Prompt> createPrompt(
            @AuthenticationPrincipal User user,
            @RequestBody Prompt prompt) {
        prompt.setUserId(user.getUsername());
        Prompt saved = promptService.create(prompt);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 2. 내 프롬프트 목록 조회 (현재 로그인한 유저의 목록만 조회)
    // GET http://localhost:8080/prompts
    @GetMapping
    public ResponseEntity<List<Prompt>> getPrompts(@AuthenticationPrincipal User user) {
        List<Prompt> prompts = promptService.getMyPrompts(user.getUsername());
        return ResponseEntity.ok(prompts);
    }

    // 3. 저장된 프롬프트 수정
    // PATCH http://localhost:8080/prompts/{id}
    @PatchMapping("/{id}")
    public ResponseEntity<Prompt> updatePrompt(@PathVariable Long id, @RequestBody Prompt modified) {
        Prompt updated = promptService.update(id, modified);
        return ResponseEntity.ok(updated);
    }

    // 4. 저장된 프롬프트 삭제
    // DELETE http://localhost:8080/prompts/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrompt(@PathVariable Long id) {
        promptService.delete(id);
        return ResponseEntity.noContent().build();
    }
}