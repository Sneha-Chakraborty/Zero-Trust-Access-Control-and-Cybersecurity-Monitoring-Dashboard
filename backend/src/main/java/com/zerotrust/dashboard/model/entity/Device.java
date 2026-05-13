package com.zerotrust.dashboard.model.entity;
import com.zerotrust.dashboard.model.enums.DeviceTrustStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name="devices")
public class Device {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String deviceName;
    private String operatingSystem;
    private String browser;
    private String ipAddress;
    @Enumerated(EnumType.STRING) private DeviceTrustStatus trustStatus;
    private LocalDateTime lastUsedAt;
    @ManyToOne(optional=false) private User owner;
}
