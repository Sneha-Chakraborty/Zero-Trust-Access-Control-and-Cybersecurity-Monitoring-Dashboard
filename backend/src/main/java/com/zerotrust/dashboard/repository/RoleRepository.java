package com.zerotrust.dashboard.repository;
import com.zerotrust.dashboard.model.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import com.zerotrust.dashboard.model.enums.RoleName; import java.util.*;
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
