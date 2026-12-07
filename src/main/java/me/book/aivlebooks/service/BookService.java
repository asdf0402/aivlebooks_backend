package me.book.aivlebooks.service;


import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Book;
import me.book.aivlebooks.exception.BookNotFoundException;
import me.book.aivlebooks.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service //서비스 계층(비즈니스 로직)이라는 표시. 스프링이 빈으로 등록해서 관리함
@RequiredArgsConstructor // Lombok: final 필드를 파라미터로 받는 생성자를 자동 생성 → 생성자 주입
public class BookService {

    private final BookRepository bookRepository; // // 스프링이 생성자를 통해 주입해 주는 의존성

    @Transactional(readOnly = true) // 이 클래스의 모든 메서드를 기본적으로 '읽기 전용 트랜잭션'으로 실행
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // 2. 도서 단건 상세 조회 + 조회수 1 증가 (BookDetailPage 진입 시) 즉 조회와 업데이트가 동시에 일어난다.
    @Transactional
    public Book getBookDetail(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        book.setViewCount(book.getViewCount() + 1);
        return book;
    }

    // 3. 신규 도서 등록 (POST /books)
    public Book create(Book book) {
        Book saved = bookRepository.save(book);
        return saved;
    }

    // 4. 도서 정보 수정 및 AI 표지 이미지 부분 갱신 (PATCH /books/{id})
    @Transactional
    public Book update(Long id, Book book) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        if (book.getTitle() != null) {
            existing.setTitle(book.getTitle());
        }
        if (book.getAuthor() != null) {
            existing.setAuthor(book.getAuthor());
        }
        if (book.getCategory() != null) {
            existing.setCategory(book.getCategory());
        }
        if (book.getContent() != null) {
            existing.setContent(book.getContent());
        }
        if (book.getCoverImageUrl() != null) {
            existing.setCoverImageUrl(book.getCoverImageUrl());
        }

        return bookRepository.save(existing);
    }

    // 5. 도서 삭제 (DELETE /books/{id})
    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    // 6. 좋아요 토글 (PATCH /books/{id}/like)
    @Transactional
    public Book toggleLike(Long id, boolean isLiked) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        int currentLikes = book.getLikeCount();
        book.setLikeCount(isLiked ? currentLikes + 1 : Math.max(0, currentLikes - 1));
        return book;
    }


}
