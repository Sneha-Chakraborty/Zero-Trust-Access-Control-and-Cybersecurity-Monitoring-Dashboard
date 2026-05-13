package com.zerotrust.dashboard.model.entity;
import com.zerotrust.dashboard.model.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name="alerts")
public class Alert {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String title;
    @Column(length=1000) private String message;
    @Enumerated(EnumType.STRING) private AlertSeverity severity;
    @Enumerated(EnumType.STRING) private AlertStatus status;
    @ManyToOne private User user;
    @ManyToOne private AccessRequest accessRequest;
    private LocalDateTime createdAt;
}
