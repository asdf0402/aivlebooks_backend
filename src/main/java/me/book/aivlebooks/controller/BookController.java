package me.book.aivlebooks.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Book;
import me.book.aivlebooks.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;

    //전체 목록 조회
    @GetMapping("/books")
    public List<Book> getBooks() {
        return bookService.getAllBooks();
    }

    //상세 조회 + 조회수 1 증가
    @GetMapping("/books/{id}")
    public Book getbook(@PathVariable Long id){
        return bookService.getBookDetail(id);
    }

    @PostMapping("/books")
    public ResponseEntity<Book> createBook(@Valid @RequestBody Book book) {
        Book saved = bookService.create(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 4. 도서 정보 수정 및 AI 표지 이미지 부분 갱신 (PATCH /books/{id})
    @PatchMapping("/books/{id}")
    public Book update(@PathVariable Long id, @RequestBody Book patchRequest) {
        return bookService.update(id, patchRequest);
    }

    // 5. 도서 삭제 (DELETE /books/{id})
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    // 6. 좋아요 토글 (PATCH /books/{id}/like?isLiked=true)
    @PatchMapping("/{id}/like")
    public ResponseEntity<Book> toggleLike(
            @PathVariable Long id,
            @RequestParam(defaultValue = "true") boolean isLiked
    ) {
        return ResponseEntity.ok(bookService.toggleLike(id, isLiked));
    }
}
