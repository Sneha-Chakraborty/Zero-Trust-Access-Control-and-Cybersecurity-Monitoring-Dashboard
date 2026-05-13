package com.zerotrust.dashboard.dto;
import com.zerotrust.dashboard.model.enums.*;
import java.util.*;
public class Requests {
    public record DeviceRequest(String deviceName, String operatingSystem, String browser, String ipAddress, Long ownerId) {}
    public record ResourceRequest(String name, ResourceType type, SensitivityLevel sensitivity, Set<RoleName> allowedRoles, boolean active) {}
    public record AccessRequestDto(Long resourceId, Long deviceId, String ipAddress) {}
    public record OtpVerifyRequest(Long accessRequestId, String otpCode) {}
    public record AlertStatusRequest(AlertStatus status) {}
    public record UserRoleUpdate(Set<RoleName> roles) {}
}
