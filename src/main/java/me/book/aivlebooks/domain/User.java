package me.book.aivlebooks.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    // 사용자가 정하는 문자열 id (예: "guest"). 자동 생성하지 않음.
    @Id
    @Column(name = "id", updatable = false)
    private String id;
}
