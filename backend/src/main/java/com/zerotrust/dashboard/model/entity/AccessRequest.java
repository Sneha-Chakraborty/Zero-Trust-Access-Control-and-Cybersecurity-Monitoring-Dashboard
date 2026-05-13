package com.zerotrust.dashboard.model.entity;
import com.zerotrust.dashboard.model.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name="access_requests")
public class AccessRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private User user;
    @ManyToOne(optional=false) private Device device;
    @ManyToOne(optional=false) private ProtectedResource resource;
    private String ipAddress;
    private int riskScore;
    private String riskLevel;
    @Enumerated(EnumType.STRING) private DecisionType decision;
    @Enumerated(EnumType.STRING) private RequestStatus status;
    private String reason;
    private String otpCode;
    private LocalDateTime otpExpiresAt;
    private LocalDateTime requestedAt;
}
