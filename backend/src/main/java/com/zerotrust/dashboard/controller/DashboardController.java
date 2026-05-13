package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.service.DashboardService;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service){this.service=service;}
    @GetMapping("/stats") public Map<String,Object> stats(){ return service.stats(); }
}
