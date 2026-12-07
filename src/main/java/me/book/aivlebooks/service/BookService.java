//bookService.findAll() -> GET /books
//bookService.findById(id) -> GET /books/{id}
//bookService.create(book) -> POST /books
//bookService.update(id, book) -> PATCH /books/{id}
//bookService.delete(id) -> DELETE /books/{id}

package me.book.aivlebooks.service;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Book;
//import me.book.aivlebooks.exception.BookNotFoundException;
import me.book.aivlebooks.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // BookService default는 readOnly
public class BookService {

    private final BookRepository bookRepository;

    // 1. 전체 목록.
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    // 2. 상세 정보.
    public Book findById(UUID id) {
        return null;
        /*
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("도서를 찾을 수 없어요. id=" + id));
         */
    }

    // 3. 도서 등록.
    @Transactional
    public Book create(Book book) {
        return null;
        /*
        return bookRepository.save(book);
         */
    }

    // 4. 정보 수정
    @Transactional
    public Book update(UUID id, Book request) {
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

        return bookRepository.save(target);
    }

    // 5. 도서 삭제
    @Transactional
    public void delete(UUID id) {
        Book target = findById(id);
        /*
        bookRepository.delete(target);
         */
    }
}
