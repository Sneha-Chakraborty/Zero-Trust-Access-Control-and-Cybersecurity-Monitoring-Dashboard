package com.zerotrust.dashboard.security;
import com.zerotrust.dashboard.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    public CustomUserDetailsService(UserRepository userRepository){this.userRepository=userRepository;}
    @Override public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var authorities = user.getRoles().stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r.getName().name())).toList();
        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail()).password(user.getPassword())
            .disabled(user.getStatus().name().equals("BLOCKED"))
            .authorities(authorities).build();
    }
}
