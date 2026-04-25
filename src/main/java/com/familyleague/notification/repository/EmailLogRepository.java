package com.familyleague.notification.repository;

import com.familyleague.notification.entity.EmailLog;
import com.familyleague.notification.entity.EmailStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    Page<EmailLog> findAllByDeletedFalse(Pageable pageable);

    Page<EmailLog> findAllByStatusAndDeletedFalse(EmailStatus status, Pageable pageable);
}
