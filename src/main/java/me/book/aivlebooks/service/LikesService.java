package me.book.aivlebooks.service;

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

    public List<Likes> get_likes(UUID user_id) {
        return likesRepository.findAll();
    }

    public Likes create_likes(UUID user_id, UUID book_id) {
        Likes newLikes = new Likes();
        newLikes.setUserId(user_id);
        newLikes.setBookId(book_id);

        likesRepository.save(newLikes);

        return newLikes;
    }

    public void delete_likes(UUID user_id, UUID book_id) {

    }

}
