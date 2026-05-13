package com.zerotrust.dashboard.service;
import com.zerotrust.dashboard.model.enums.AlertStatus;
import com.zerotrust.dashboard.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class DashboardService {
    private final UserRepository users; private final DeviceRepository devices; private final ProtectedResourceRepository resources;
    private final AccessRequestRepository requests; private final AlertRepository alerts;
    public DashboardService(UserRepository users, DeviceRepository devices, ProtectedResourceRepository resources, AccessRequestRepository requests, AlertRepository alerts){
        this.users=users; this.devices=devices; this.resources=resources; this.requests=requests; this.alerts=alerts;
    }
    public Map<String,Object> stats(){
        var all=requests.findAll();
        return Map.of(
            "totalUsers", users.count(),
            "totalDevices", devices.count(),
            "totalResources", resources.count(),
            "totalRequests", all.size(),
            "allowed", all.stream().filter(r->r.getDecision()!=null && r.getDecision().name().equals("ALLOW")).count(),
            "denied", all.stream().filter(r->r.getDecision()!=null && r.getDecision().name().equals("DENY")).count(),
            "stepUp", all.stream().filter(r->r.getDecision()!=null && r.getDecision().name().equals("STEP_UP_AUTH")).count(),
            "highRisk", all.stream().filter(r->r.getRiskScore()>=71).count(),
            "openAlerts", alerts.countByStatus(AlertStatus.OPEN)
        );
    }
}
