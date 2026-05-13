package com.zerotrust.dashboard.repository;
import com.zerotrust.dashboard.model.entity.AccessRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {
    List<AccessRequest> findByUserIdOrderByRequestedAtDesc(Long userId);
}
