package me.book.aivlebooks.repository;

import me.book.aivlebooks.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
