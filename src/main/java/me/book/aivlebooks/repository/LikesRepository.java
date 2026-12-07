package me.book.aivlebooks.repository;

import me.book.aivlebooks.domain.Likes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LikesRepository extends JpaRepository<Likes, UUID> {
    List<Likes> findByUserId(String userId);
    void deleteByUserIdAndBookId(String userId, UUID bookId);
}
