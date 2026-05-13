package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.dto.AuthDtos.*;
import com.zerotrust.dashboard.service.AuthService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){this.service=service;}
    @PostMapping("/register") public void register(@RequestBody RegisterRequest req){ service.register(req); }
    @PostMapping("/login") public AuthResponse login(@RequestBody LoginRequest req){ return service.login(req); }
}
