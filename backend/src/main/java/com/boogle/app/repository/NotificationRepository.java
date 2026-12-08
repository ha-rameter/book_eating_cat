package com.boogle.app.repository;

import com.boogle.app.entity.Member;
import com.boogle.app.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop30ByReceiverIdOrderByCreatedAtDescIdDesc(Long receiverId);

    long countByReceiverIdAndReadFalse(Long receiverId);

    @Query("select m from Member m where m.role = 'ADMIN'")
    List<Member> findAdmins();

    @Modifying
    @Query("update Notification n set n.read = true where n.receiver.id = :receiverId and n.read = false")
    int markAllRead(@Param("receiverId") Long receiverId);
}
