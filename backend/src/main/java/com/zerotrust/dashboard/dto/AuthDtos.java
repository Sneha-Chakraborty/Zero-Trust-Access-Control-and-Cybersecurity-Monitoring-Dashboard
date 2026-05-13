package com.zerotrust.dashboard.dto;
import com.zerotrust.dashboard.model.enums.*;
import java.util.*;
public class AuthDtos {
    public record RegisterRequest(String fullName, String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(String token, Long userId, String fullName, String email, Set<RoleName> roles) {}
}
