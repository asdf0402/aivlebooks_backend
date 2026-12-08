package me.book.aivlebooks.domain;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "prompts")
public class Prompt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false)
    private Long id;

    //제목은 선택값!비어있으면 저장 후 "프롬프트{id}"로 자동 설정
    // 책 등록창에서 제목까지 정하는 구역 만들면 너무 복잡...
    private String title;

    @Column(name = "content", nullable = false, length = 1000)
    @NotBlank(message = "프롬프트를 작성해주세요")
    private String content;

    @Column(nullable = false)
    private String userId= "Guest";

    @PrePersist public void prePersist() {
        if(this.userId== null|| this.userId.isBlank()) {
            this.userId= "Guest";
        }
    }
}
