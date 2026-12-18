package com.boogle.app.repository;

import com.boogle.app.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<Member> findByLoginId(String loginId);
    boolean existsByLoginId(String loginId);
    Optional<Member> findByProviderAndProviderId(String provider, String providerId);
    Optional<Member> findByLoginIdIgnoreCase(String loginId);
    boolean existsByLoginIdIgnoreCase(String loginId);
}
