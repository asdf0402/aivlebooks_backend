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
@RequestMapping("/books") // Base URL 매핑
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    // 1. 도서 목록 (GET /books)
    @GetMapping
    public ResponseEntity<List<Book>> getBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    // 2. 상세 정보 (GET /books/{id})
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookDetail(id));
    }

    // 3. 도서 등록 (POST /books)
    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody Book book) {
        Book saved = bookService.create(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 4. 정보 수정 (PATCH /books/{id})
    @PatchMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable Long id, @RequestBody Book patchRequest) {
        return ResponseEntity.ok(bookService.update(id, patchRequest));
    }

    // 5. 도서 삭제 (DELETE /books/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
