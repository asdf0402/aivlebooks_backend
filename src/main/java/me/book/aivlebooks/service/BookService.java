//bookService.findAll() -> GET /books
//bookService.findById(id) -> GET /books/{id}
//bookService.create(book) -> POST /books
//bookService.update(id, book) -> PATCH /books/{id}
//bookService.delete(id) -> DELETE /books/{id}

// 지금은 일단 임포트 주석처리해놓고, return은 빈 값 반환하게 해놓았습니다.


package me.book.aivlebooks.service;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Book;
//import me.book.aivlebooks.exception.BookNotFoundException;
//import me.book.aivlebooks.repository.BookRepository;
import me.book.aivlebooks.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // BookService default는 readOnly
public class BookService {
    private final BookRepository bookRepository;

    // 1. 전체 목록.
    public List<Book> findAll() {
        return List.of();
        /*
        return bookRepository.findAll();
         */
    }

    // 2. 상세 정보.
    public Book findById(Long id) {
        return null;
        /*
        return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException("도서를 찾을 수 없어요. id=" + id));
         */
    }

    // 3. 도서 등록.
    @Transactional
    public Book create(Book book) {
        return null;
        /*
        if (book.getCreatedAt() == null) {
            book.setCreatedAt(LocalDateTime.now().toString());
        }
        if (book.getUpdatedAt() == null) {
            book.setUpdatedAt(LocalDateTime.now().toString());
        }
        return bookRepository.save(book);
        */
    }

    // 4. 정보 수정
    @Transactional
    public Book update(Long id, Book request) {
        return null;
        /* Frontend에서 null이 아닌 값을 받으면 그 값으로 업데이트.
        Book target = findById(id);
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            target.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null && !request.getAuthor().isBlank()) {
            target.setAuthor(request.getAuthor());
        }
        if (request.getCategory() != null) {
            target.setCategory(request.getCategory());
        }
        if (request.getContent() != null) {
            target.setContent(request.getContent());
        }
        if (request.getCoverImageUrl() != null) {
            target.setCoverImageUrl(request.getCoverImageUrl());
        }

        target.setUpdatedAt(LocalDateTime.now().toString());
        return bookRepository.save(target);
         */
    }

    // 5. 도서 삭제
    @Transactional
    public void delete(Long id) {
        /*
        Book target = findById(id);
        bookRepository.delete(target);
         */
    }
}
