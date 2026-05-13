package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.dto.Requests.UserRoleUpdate;
import com.zerotrust.dashboard.model.entity.*;
import com.zerotrust.dashboard.model.enums.*;
import com.zerotrust.dashboard.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/users")
public class UserController {
    private final UserRepository users; private final RoleRepository roles; private final PasswordEncoder encoder;
    public UserController(UserRepository users, RoleRepository roles, PasswordEncoder encoder){this.users=users;this.roles=roles;this.encoder=encoder;}
    @GetMapping public List<User> all(){ return users.findAll(); }
    @PutMapping("/{id}/block") public User block(@PathVariable Long id){ var u=users.findById(id).orElseThrow(); u.setStatus(UserStatus.BLOCKED); return users.save(u); }
    @PutMapping("/{id}/unblock") public User unblock(@PathVariable Long id){ var u=users.findById(id).orElseThrow(); u.setStatus(UserStatus.ACTIVE); return users.save(u); }
    @PutMapping("/{id}/roles") public User roles(@PathVariable Long id, @RequestBody UserRoleUpdate req){
        var u=users.findById(id).orElseThrow(); u.getRoles().clear();
        req.roles().forEach(rn -> u.getRoles().add(roles.findByName(rn).orElseThrow()));
        return users.save(u);
    }
}
