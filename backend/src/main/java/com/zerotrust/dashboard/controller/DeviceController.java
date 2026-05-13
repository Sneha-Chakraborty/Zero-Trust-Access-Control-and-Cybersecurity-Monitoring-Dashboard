package com.zerotrust.dashboard.controller;
import com.zerotrust.dashboard.dto.Requests.DeviceRequest;
import com.zerotrust.dashboard.model.entity.Device;
import com.zerotrust.dashboard.model.enums.DeviceTrustStatus;
import com.zerotrust.dashboard.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
@RestController @RequestMapping("/api/devices")
public class DeviceController {
    private final DeviceRepository devices; private final UserRepository users;
    public DeviceController(DeviceRepository devices, UserRepository users){this.devices=devices;this.users=users;}
    @GetMapping public List<Device> all(){ return devices.findAll(); }
    @GetMapping("/user/{id}") public List<Device> byUser(@PathVariable Long id){ return devices.findByOwnerId(id); }
    @PostMapping("/register") public Device register(@RequestBody DeviceRequest req){
        var owner=users.findById(req.ownerId()).orElseThrow();
        return devices.save(Device.builder().deviceName(req.deviceName()).operatingSystem(req.operatingSystem()).browser(req.browser())
            .ipAddress(req.ipAddress()).owner(owner).trustStatus(DeviceTrustStatus.UNTRUSTED).lastUsedAt(LocalDateTime.now()).build());
    }
    @PutMapping("/{id}/trust") public Device trust(@PathVariable Long id){ var d=devices.findById(id).orElseThrow(); d.setTrustStatus(DeviceTrustStatus.TRUSTED); return devices.save(d); }
    @PutMapping("/{id}/block") public Device block(@PathVariable Long id){ var d=devices.findById(id).orElseThrow(); d.setTrustStatus(DeviceTrustStatus.BLOCKED); return devices.save(d); }
}
