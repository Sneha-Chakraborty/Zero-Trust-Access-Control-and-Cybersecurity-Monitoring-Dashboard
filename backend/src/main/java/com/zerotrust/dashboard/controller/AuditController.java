package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.model.entity.AuditLog;
import com.zerotrust.dashboard.repository.AuditLogRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/audit-logs")
public class AuditController {
    private final AuditLogRepository repo;
    public AuditController(AuditLogRepository repo){this.repo=repo;}
    @GetMapping public List<AuditLog> all(){ return repo.findAllByOrderByCreatedAtDesc(); }
}
