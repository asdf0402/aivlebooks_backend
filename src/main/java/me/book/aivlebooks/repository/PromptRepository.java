package me.book.aivlebooks.repository;

import me.book.aivlebooks.domain.Prompt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromptRepository extends JpaRepository<Prompt, Long> {

    List<Prompt> findByUserIdOrderByIdAsc(String userId);
}