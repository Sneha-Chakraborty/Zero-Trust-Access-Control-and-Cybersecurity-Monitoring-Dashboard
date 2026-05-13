package com.zerotrust.dashboard.config;
import com.zerotrust.dashboard.model.entity.*;
import com.zerotrust.dashboard.model.enums.*;
import com.zerotrust.dashboard.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.*;
@Configuration
public class DataSeeder {
    @Bean CommandLineRunner seed(RoleRepository roleRepo, UserRepository userRepo, DeviceRepository deviceRepo,
                                  ProtectedResourceRepository resourceRepo, PasswordEncoder encoder) {
        return args -> {
            for(RoleName rn: RoleName.values()) roleRepo.findByName(rn).orElseGet(() -> roleRepo.save(Role.builder().name(rn).build()));
            if(userRepo.count()==0){
                var adminRole=roleRepo.findByName(RoleName.ADMIN).orElseThrow();
                var analystRole=roleRepo.findByName(RoleName.ANALYST).orElseThrow();
                var userRole=roleRepo.findByName(RoleName.USER).orElseThrow();
                User admin=User.builder().fullName("Admin User").email("admin@zt.com").password(encoder.encode("admin123")).status(UserStatus.ACTIVE).build(); admin.getRoles().add(adminRole);
                User analyst=User.builder().fullName("Security Analyst").email("analyst@zt.com").password(encoder.encode("analyst123")).status(UserStatus.ACTIVE).build(); analyst.getRoles().add(analystRole);
                User user=User.builder().fullName("Normal User").email("user@zt.com").password(encoder.encode("user123")).status(UserStatus.ACTIVE).build(); user.getRoles().add(userRole);
                userRepo.saveAll(List.of(admin, analyst, user));
                deviceRepo.save(Device.builder().deviceName("Admin Windows Laptop").operatingSystem("Windows").browser("Edge").ipAddress("127.0.0.1").trustStatus(DeviceTrustStatus.TRUSTED).owner(admin).lastUsedAt(LocalDateTime.now()).build());
                deviceRepo.save(Device.builder().deviceName("User Unknown Device").operatingSystem("Windows").browser("Chrome").ipAddress("10.0.0.5").trustStatus(DeviceTrustStatus.UNTRUSTED).owner(user).lastUsedAt(LocalDateTime.now()).build());
                resourceRepo.save(ProtectedResource.builder().name("Security Logs").type(ResourceType.CLOUD_SERVICE).sensitivity(SensitivityLevel.HIGH).allowedRoles(Set.of(RoleName.ADMIN, RoleName.ANALYST)).active(true).build());
                resourceRepo.save(ProtectedResource.builder().name("Payroll Database").type(ResourceType.DATABASE).sensitivity(SensitivityLevel.CRITICAL).allowedRoles(Set.of(RoleName.ADMIN)).active(true).build());
                resourceRepo.save(ProtectedResource.builder().name("HR Documents").type(ResourceType.FILE).sensitivity(SensitivityLevel.MEDIUM).allowedRoles(Set.of(RoleName.ADMIN, RoleName.USER)).active(true).build());
            }
        };
    }
}
