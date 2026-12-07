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
@Entity //이 클래스가 엔티티라는 걸 명시해줌
@Table(name = "books")
@Getter //생성자 초기화 대신 어노테이션 사용
@Setter //
@NoArgsConstructor //JPA가 쓰는 생성자
@AllArgsConstructor //개발자가 객체를 편하게 만들 때 쓰는 생성자
public class Book {

    @Id // 이 필드가 기본키(PK)라는 표시, 이걸로 jpa는 각 객체를 구분
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 기본키 값을 DB가 자동으로 생성하도록 맡김
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId = "Guest"; //객체를 만들 때 값을 따로 안 넣으면 "Guest"가 기본값

    @Column(nullable = false, length = 200)
    @NotBlank(message = "제목은 필수입니다.")
    private String title;

    @Column(nullable = false)
    @NotBlank(message = "저자는 필수입니다.")
    private String author;

    @Column(nullable = false)
    @NotBlank(message = "장르는 필수입니다.")
    private String category;

    @Lob //@Lob을 붙이면 긴 글을 담을 수 있는 컬럼 String으로는 담을 수 있는 내용이 한계가 있음
    @Column(nullable = false)
    @NotBlank(message = "줄거리는 필수입니다.")
    private String content;

    @Lob //url이 길 수도 있기 때문에
    @Column(name = "cover_image_url")
    private String coverImageUrl;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @Column(name = "like_count", nullable = false)
    private Integer likeCount =0;

    @PrePersist
    public void prePersist() {
        if (this.userId == null || this.userId.isBlank()) this.userId = "Guest";
        if (this.viewCount == null) this.viewCount = 0;
        if (this.likeCount == null) this.likeCount = 0;
    }

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
