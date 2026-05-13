package com.zerotrust.dashboard.service;
import com.zerotrust.dashboard.dto.AuthDtos.*;
import com.zerotrust.dashboard.model.entity.*;
import com.zerotrust.dashboard.model.enums.*;
import com.zerotrust.dashboard.repository.*;
import com.zerotrust.dashboard.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
@Service
public class AuthService {
    private final UserRepository users; private final RoleRepository roles; private final PasswordEncoder encoder;
    private final AuthenticationManager authManager; private final JwtService jwt; private final AuditService audit;
    public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder encoder, AuthenticationManager authManager, JwtService jwt, AuditService audit){
        this.users=users; this.roles=roles; this.encoder=encoder; this.authManager=authManager; this.jwt=jwt; this.audit=audit;
    }
    public void register(RegisterRequest req){
        if(users.existsByEmail(req.email())) throw new RuntimeException("Email already registered");
        Role userRole=roles.findByName(RoleName.USER).orElseThrow();
        User user=User.builder().fullName(req.fullName()).email(req.email()).password(encoder.encode(req.password()))
            .status(UserStatus.ACTIVE).failedLoginAttempts(0).build();
        user.getRoles().add(userRole);
        users.save(user);
        audit.log(req.email(),"REGISTER",null,null,null,null,"New user registered");
    }
    public AuthResponse login(LoginRequest req){
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
            User user=users.findByEmail(req.email()).orElseThrow();
            user.setFailedLoginAttempts(0); user.setLastLoginAt(LocalDateTime.now()); users.save(user);
            var details=org.springframework.security.core.userdetails.User.withUsername(user.getEmail()).password(user.getPassword())
                .authorities(user.getRoles().stream().map(r -> "ROLE_"+r.getName().name()).toArray(String[]::new)).build();
            String token=jwt.generateToken(details);
            audit.log(req.email(),"LOGIN_SUCCESS",null,null,null,null,"User logged in");
            return new AuthResponse(token,user.getId(),user.getFullName(),user.getEmail(),user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
        } catch(Exception ex) {
            users.findByEmail(req.email()).ifPresent(u->{u.setFailedLoginAttempts(u.getFailedLoginAttempts()+1); users.save(u);});
            audit.log(req.email(),"LOGIN_FAILURE",null,null,null,null,"Failed login attempt");
            throw ex;
        }
    }
}
