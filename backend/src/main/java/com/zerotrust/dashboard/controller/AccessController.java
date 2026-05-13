package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.dto.Requests.*;
import com.zerotrust.dashboard.model.entity.AccessRequest;
import com.zerotrust.dashboard.repository.AccessRequestRepository;
import com.zerotrust.dashboard.service.AccessService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/access")
public class AccessController {
    private final AccessService service; private final AccessRequestRepository repo;
    public AccessController(AccessService service, AccessRequestRepository repo){this.service=service;this.repo=repo;}
    @PostMapping("/request") public AccessRequest request(Authentication auth, @RequestBody AccessRequestDto dto){ return service.requestAccess(auth.getName(), dto); }
    @PostMapping("/verify-otp") public AccessRequest otp(Authentication auth, @RequestBody OtpVerifyRequest dto){ return service.verifyOtp(auth.getName(), dto); }
    @GetMapping("/all") public List<AccessRequest> all(){ return repo.findAll(); }
    @GetMapping("/my/{userId}") public List<AccessRequest> mine(@PathVariable Long userId){ return repo.findByUserIdOrderByRequestedAtDesc(userId); }
}
