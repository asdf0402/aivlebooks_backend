package me.book.aivlebooks.service;

import lombok.RequiredArgsConstructor;
import me.book.aivlebooks.domain.Prompt;
import me.book.aivlebooks.repository.PromptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PromptService {

    private final PromptRepository promptRepository;

    // 1. 프롬프트 생성 (마이페이지 등록 & 도서 등록 시 저장)
    @Transactional
    public Prompt create(Prompt prompt) {
        // 먼저 DB에 저장해서 id(1, 2, 3...)를 발급받음
        Prompt saved = promptRepository.save(prompt);

        // 제목이 비어있다면 "프롬프트1", "프롬프트2" 형태로 자동 채움 (@Transactional 더티 체킹으로 자동 UPDATE)
        if (saved.getTitle() == null || saved.getTitle().isBlank()) {
            saved.setTitle("프롬프트" + saved.getId());
        }

        return saved;
    }

    // 2. 내 프롬프트 목록 조회 (마이페이지 & 도서 등록 페이지 셀렉트 버튼용)
    @Transactional(readOnly = true)
    public List<Prompt> getMyPrompts(String userId) {
        return promptRepository.findByUserIdOrderByIdAsc(userId);
    }

    // 3. 프롬프트 수정 (마이페이지에서 제목이나 내용 수정)
    @Transactional
    public Prompt update(Long id, Prompt modified) {
        Prompt prompt = promptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 프롬프트를 찾을 수 없습니다. id=" + id));

        // 수정 요청이 들어온 필드만 골라서 변경 (더티 체킹으로 자동 UPDATE)
        if (modified.getTitle() != null && !modified.getTitle().isBlank()) {
            prompt.setTitle(modified.getTitle());
        }
        if (modified.getContent() != null && !modified.getContent().isBlank()) {
            prompt.setContent(modified.getContent());
        }

        return prompt;
    }

    // 4. 프롬프트 삭제 (마이페이지에서 삭제)
    @Transactional
    public void delete(Long id) {
        if (!promptRepository.existsById(id)) {
            throw new IllegalArgumentException("해당 프롬프트를 찾을 수 없습니다. id=" + id);
        }
        promptRepository.deleteById(id);
    }
}