package me.book.aivlebooks.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Likes;
import me.book.aivlebooks.repository.LikesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class LikesService {
    private final LikesRepository likesRepository;

    public List<Likes> get_likes(String userId) {
        return likesRepository.findByUserId(userId);
    }

    public Likes create_likes(String userId, Long bookId) {
        Likes newLikes = new Likes();
        newLikes.setUserId(userId);
        newLikes.setBookId(bookId);

        likesRepository.save(newLikes);

        return newLikes;
    }

    @Transactional
    public void delete_likes(String userId, Long bookId) {
        likesRepository.deleteByUserIdAndBookId(userId, bookId);
    }
}