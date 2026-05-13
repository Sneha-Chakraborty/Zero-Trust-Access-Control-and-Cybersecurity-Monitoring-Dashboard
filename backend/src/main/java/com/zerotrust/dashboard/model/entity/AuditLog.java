package com.zerotrust.dashboard.model.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name="audit_logs")
public class AuditLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String actorEmail;
    private String action;
    private String resourceName;
    private String ipAddress;
    private Integer riskScore;
    private String decision;
    @Column(length=1500) private String details;
    private LocalDateTime createdAt;
}
