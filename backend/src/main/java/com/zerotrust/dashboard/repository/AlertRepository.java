package com.zerotrust.dashboard.repository;
import com.zerotrust.dashboard.model.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*; import com.zerotrust.dashboard.model.enums.AlertStatus;
public interface AlertRepository extends JpaRepository<Alert, Long> {
    long countByStatus(AlertStatus status); List<Alert> findAllByOrderByCreatedAtDesc();
}
