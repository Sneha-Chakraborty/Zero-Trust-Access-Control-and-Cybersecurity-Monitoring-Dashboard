package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.dto.Requests.AlertStatusRequest;
import com.zerotrust.dashboard.model.entity.Alert;
import com.zerotrust.dashboard.repository.AlertRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/alerts")
public class AlertController {
    private final AlertRepository repo;
    public AlertController(AlertRepository repo){this.repo=repo;}
    @GetMapping public List<Alert> all(){ return repo.findAllByOrderByCreatedAtDesc(); }
    @PutMapping("/{id}/status") public Alert status(@PathVariable Long id, @RequestBody AlertStatusRequest req){ var a=repo.findById(id).orElseThrow(); a.setStatus(req.status()); return repo.save(a); }
}
