package me.book.aivlebooks.service;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Book;
import me.book.aivlebooks.exception.BookNotFoundException;
import me.book.aivlebooks.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    // 1. 도서 전체 조회
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> findAll() {
        return getAllBooks();
    }

    // 2. 도서 상세 조회
    public Book getBookDetail(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() ->
                        new BookNotFoundException(id));
    }

    public Book findById(Long id) {
        return getBookDetail(id);
    }

    // 3. 도서 등록
    @Transactional
    public Book create(Book book) {
        return bookRepository.save(book);
    }

    // 4. 도서 수정
    @Transactional
    public Book update(Long id, Book request) {

        Book target = bookRepository.findById(id)
                .orElseThrow(() ->
                        new BookNotFoundException(
                                "수정할 도서를 찾을 수 없습니다. id=" + id
                        ));

        if (request.getTitle() != null
                && !request.getTitle().isBlank()) {
            target.setTitle(request.getTitle());
        }

        if (request.getAuthor() != null
                && !request.getAuthor().isBlank()) {
            target.setAuthor(request.getAuthor());
        }

        if (request.getCategory() != null
                && !request.getCategory().isBlank()) {
            target.setCategory(request.getCategory());
        }

        if (request.getContent() != null
                && !request.getContent().isBlank()) {
            target.setContent(request.getContent());
        }

        if (request.getCoverImageUrl() != null) {
            target.setCoverImageUrl(request.getCoverImageUrl());
        }

        return bookRepository.save(target);
    }

    // 5. 도서 삭제
    @Transactional
    public void deleteBook(Long id) {

        Book target = bookRepository.findById(id)
                .orElseThrow(() ->
                        new BookNotFoundException(
                                "삭제할 도서를 찾을 수 없습니다. id=" + id
                        ));

        bookRepository.delete(target);
    }

    @Transactional
    public void delete(Long id) {
        deleteBook(id);
    }
}