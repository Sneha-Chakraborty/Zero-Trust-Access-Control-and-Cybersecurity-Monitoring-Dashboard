package com.zerotrust.dashboard.model.entity;
import com.zerotrust.dashboard.model.enums.RoleName;
import jakarta.persistence.*;
import lombok.*;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name="roles")
public class Role {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Enumerated(EnumType.STRING) @Column(unique=true, nullable=false) private RoleName name;
}
