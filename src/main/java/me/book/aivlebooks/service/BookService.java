package me.book.aivlebooks.service;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Book;
//import me.book.aivlebooks.exception.BookNotFoundException;
import me.book.aivlebooks.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    // 도서 목록 (GET /books)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    public List<Book> findAll() { return getAllBooks(); } // 별칭

    // 상세 조회 (GET /books/{id})
    public Book getBookDetail(Long id) {
        return bookRepository.findById(id);
//        return bookRepository.findById(id)
//                .orElseThrow(() -> new BookNotFoundException("도서를 찾을 수 없습니다. id=" + id));
    }
    public Book findById(Long id) { return getBookDetail(id); } // 별칭

    // 도서 등록 (POST /books)
    @Transactional
    public Book create(Book book) {
        return bookRepository.save(book);
    }

    // 정보 수정 (PATCH /books/{id})
    @Transactional
    public Book update(Long id, Book request) {
        Book target = getBookDetail(id);

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            target.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null && !request.getAuthor().isBlank()) {
            target.setAuthor(request.getAuthor());
        }
        if (request.getCategory() != null && !request.getCategory().isBlank()) {
            target.setCategory(request.getCategory());
        }
        if (request.getContent() != null && !request.getContent().isBlank()) {
            target.setContent(request.getContent());
        }
        if (request.getCoverImageUrl() != null) {
            target.setCoverImageUrl(request.getCoverImageUrl());
        }

        return bookRepository.save(target);
    }

    // 도서 삭제 (DELETE /books/{id})
    @Transactional
    public void deleteBook(Long id) {
//        if (!bookRepository.existsById(id)) {
//            throw new BookNotFoundException("삭제할 도서를 찾을 수 없습니다. id=" + id);
//        }
        bookRepository.deleteById(id);
    }
    public void delete(Long id) { deleteBook(id); } // 별칭
}
