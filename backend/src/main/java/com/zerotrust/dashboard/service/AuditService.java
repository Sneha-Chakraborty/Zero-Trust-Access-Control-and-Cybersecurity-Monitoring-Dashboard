package com.zerotrust.dashboard.service;
import com.zerotrust.dashboard.model.entity.AuditLog;
import com.zerotrust.dashboard.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
@Service
public class AuditService {
    private final AuditLogRepository repo;
    public AuditService(AuditLogRepository repo){this.repo=repo;}
    public void log(String email, String action, String resource, String ip, Integer risk, String decision, String details){
        repo.save(AuditLog.builder().actorEmail(email).action(action).resourceName(resource).ipAddress(ip)
            .riskScore(risk).decision(decision).details(details).createdAt(LocalDateTime.now()).build());
    }
}
