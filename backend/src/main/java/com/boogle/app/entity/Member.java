package com.boogle.app.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "Members",
       uniqueConstraints = @UniqueConstraint(columnNames = {"provider", "provider_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "login_id", unique = true, length = 20)
    private String loginId;            // 회원 아이디

    @Column(unique = true, length = 255)
    private String email;              // 구글 이메일

    @Column(length = 100)
    private String password;           // BCrypt 암호

    @Column(nullable = false, length = 50)
    private String username;           // 닉네임

    @Column(length = 30)
    private String provider = "LOCAL"; // LOCAL 또는 GOOGLE

    @Column(name = "provider_id", length = 100)
    private String providerId;         // 구글 고유 id

    @Column(nullable = false, length = 20)
    private String role = "USER";

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime termsAgreedAt;   // 약관·개인정보 동의 시각

    public static final String ADMIN_DISPLAY_NAME = "도서관지기";

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isDeleted() {
        return "DELETED".equals(provider);
    }

    public String getUsername() {
        return isAdmin() ? ADMIN_DISPLAY_NAME : username;
    }

}