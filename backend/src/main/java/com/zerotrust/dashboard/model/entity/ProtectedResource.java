package com.zerotrust.dashboard.model.entity;
import com.zerotrust.dashboard.model.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name="protected_resources")
public class ProtectedResource {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Enumerated(EnumType.STRING) private ResourceType type;
    @Enumerated(EnumType.STRING) private SensitivityLevel sensitivity;
    @ElementCollection(fetch=FetchType.EAGER) @Enumerated(EnumType.STRING)
    @CollectionTable(name="resource_allowed_roles", joinColumns=@JoinColumn(name="resource_id"))
    @Column(name="role_name")
    @Builder.Default private Set<RoleName> allowedRoles = new HashSet<>();
    private boolean active;
}
