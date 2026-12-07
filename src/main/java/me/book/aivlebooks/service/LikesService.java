package me.book.aivlebooks.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Likes;
import me.book.aivlebooks.repository.LikesRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class LikesService {
    private final LikesRepository likesRepository;

    public List<Likes> get_likes(String user_id) {
        return likesRepository.findByUserId(user_id);
    }

    public Likes create_likes(String user_id, UUID book_id) {
        Likes newLikes = new Likes();
        newLikes.setUserId(user_id);
        newLikes.setBookId(book_id);

        likesRepository.save(newLikes);

        return newLikes;
    }

    @Transactional
    public void delete_likes(String user_id, UUID book_id) {
        likesRepository.deleteByUserIdAndBookId(user_id, book_id);
    }
}