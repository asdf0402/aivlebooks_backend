package me.book.aivlebooks.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false)
    private Long id;

    @Column(name = "title", nullable = false)
    @NotBlank(message = "제목을 입력해주세요.")
    private String title;

    @Column(name = "author", nullable = false)
    @NotBlank(message = "작가명을 입력해주세요.")
    private String author;

    @Column(name = "category", nullable = false)
    @NotBlank(message = "장르를 선택해주세요.")
    private String category;

    @Lob
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    @NotBlank(message = "내용을 입력해주세요.")
    private String content;

    @Lob
    @Column(name = "cover_image_url", columnDefinition = "TEXT")
    private String coverImageUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
