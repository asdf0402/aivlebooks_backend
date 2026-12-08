package me.book.aivlebooks.controller;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Prompt;
import me.book.aivlebooks.service.PromptService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/prompts")
public class PromptController {

    private final PromptService promptService;

    // 1. 새 프롬프트 저장 (마이페이지 등록 & 도서 등록 시 저장)
    // POST http://localhost:8080/prompts
    @PostMapping
    public ResponseEntity<Prompt> createPrompt(@RequestBody Prompt prompt) {
        Prompt saved = promptService.create(prompt);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 2. 내 프롬프트 목록 조회 (마이페이지 & 도서 등록 셀렉트 버튼용)
    // GET http://localhost:8080/prompts?userId=Guest
    @GetMapping
    public ResponseEntity<List<Prompt>> getPrompts(@RequestParam(defaultValue = "Guest") String userId) {
        List<Prompt> prompts = promptService.getMyPrompts(userId);
        return ResponseEntity.ok(prompts);
    }

    // 3. 저장된 프롬프트 수정 (마이페이지)
    // PATCH http://localhost:8080/prompts/{id}
    @PatchMapping("/{id}")
    public ResponseEntity<Prompt> updatePrompt(@PathVariable Long id, @RequestBody Prompt modified) {
        Prompt updated = promptService.update(id, modified);
        return ResponseEntity.ok(updated);
    }

    // 4. 저장된 프롬프트 삭제 (마이페이지)
    // DELETE http://localhost:8080/prompts/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrompt(@PathVariable Long id) {
        promptService.delete(id);
        return ResponseEntity.noContent().build();
    }
}