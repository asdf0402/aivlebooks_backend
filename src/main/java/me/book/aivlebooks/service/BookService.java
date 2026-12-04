package me.book.aivlebooks.service;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Book;
import me.book.aivlebooks.exception.BookNotFoundException;
import me.book.aivlebooks.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // 기본은 읽기 전용 (조회 성능 최적화)
public class BookService {

    private final BookRepository bookRepository;

    // 1. 도서 전체 목록 조회 (GET /books)
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    // 2. 도서 상세 조회 (GET /books/{id})
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("해당 도서를 찾을 수 없습니다. id=" + id));
    }

    // 3. 신규 도서 등록 (POST /books)
    @Transactional // 쓰기 트랜잭션 적용
    public Book create(Book book) {
        if (book.getCreatedAt() == null) {
            book.setCreatedAt(LocalDateTime.now().toString());
        }
        if (book.getUpdatedAt() == null) {
            book.setUpdatedAt(LocalDateTime.now().toString());
        }
        return bookRepository.save(book);
    }

    // 4. 도서 부분 수정 (PATCH /books/{id}) - AI 표지 생성 및 정보 수정 공용
    @Transactional
    public Book update(Long id, Book request) {
        // 기존 도서 조회 (없으면 404 예외)
        Book target = findById(id);

        // Frontend가 보낸 값 중 null이 아닌 필드만 선택적 갱신 (PATCH 특성)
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
        // AI 표지 생성 시 프론트엔드가 보낸 base64 Data URL 반영
        if (request.getCoverImageUrl() != null) {
            target.setCoverImageUrl(request.getCoverImageUrl());
        }

        target.setUpdatedAt(LocalDateTime.now().toString());

        return bookRepository.save(target);
    }

    // 5. 도서 삭제 (DELETE /books/{id})
    @Transactional
    public void delete(Long id) {
        Book target = findById(id);
        bookRepository.delete(target);
    }
}
