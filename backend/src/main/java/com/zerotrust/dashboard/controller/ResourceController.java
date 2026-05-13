package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.dto.Requests.ResourceRequest;
import com.zerotrust.dashboard.model.entity.ProtectedResource;
import com.zerotrust.dashboard.repository.ProtectedResourceRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/resources")
public class ResourceController {
    private final ProtectedResourceRepository repo;
    public ResourceController(ProtectedResourceRepository repo){this.repo=repo;}
    @GetMapping public List<ProtectedResource> all(){ return repo.findAll(); }
    @PostMapping public ProtectedResource create(@RequestBody ResourceRequest r){
        return repo.save(ProtectedResource.builder().name(r.name()).type(r.type()).sensitivity(r.sensitivity()).allowedRoles(r.allowedRoles()).active(r.active()).build());
    }
    @PutMapping("/{id}") public ProtectedResource update(@PathVariable Long id, @RequestBody ResourceRequest r){
        var pr=repo.findById(id).orElseThrow(); pr.setName(r.name()); pr.setType(r.type()); pr.setSensitivity(r.sensitivity()); pr.setAllowedRoles(r.allowedRoles()); pr.setActive(r.active()); return repo.save(pr);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id){ repo.deleteById(id); }
}
