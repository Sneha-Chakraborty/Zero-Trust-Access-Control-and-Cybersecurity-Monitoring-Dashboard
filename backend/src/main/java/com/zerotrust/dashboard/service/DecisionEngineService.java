package com.zerotrust.dashboard.service;
import com.zerotrust.dashboard.model.entity.*;
import com.zerotrust.dashboard.model.enums.*;
import org.springframework.stereotype.Service;
record DecisionResult(DecisionType decision, RequestStatus status, String reason) {}
@Service
public class DecisionEngineService {
    public DecisionResult decide(User user, Device device, ProtectedResource resource, RiskResult risk) {
        boolean roleAllowed = user.getRoles().stream().anyMatch(r -> resource.getAllowedRoles().contains(r.getName()));
        if(user.getStatus()==UserStatus.BLOCKED) return new DecisionResult(DecisionType.DENY, RequestStatus.DENIED, "User is blocked");
        if(device.getTrustStatus()==DeviceTrustStatus.BLOCKED) return new DecisionResult(DecisionType.DENY, RequestStatus.DENIED, "Device is blocked");
        if(!resource.isActive()) return new DecisionResult(DecisionType.DENY, RequestStatus.DENIED, "Resource is inactive");
        if(!roleAllowed) return new DecisionResult(DecisionType.DENY, RequestStatus.DENIED, "Role is not allowed for this resource");
        if(resource.getSensitivity()==SensitivityLevel.CRITICAL && device.getTrustStatus()!=DeviceTrustStatus.TRUSTED)
            return new DecisionResult(DecisionType.DENY, RequestStatus.DENIED, "Critical resource requires trusted device");
        if(risk.score() <= 30) return new DecisionResult(DecisionType.ALLOW, RequestStatus.ALLOWED, "Low risk and policy matched");
        if(risk.score() <= 70) return new DecisionResult(DecisionType.STEP_UP_AUTH, RequestStatus.STEP_UP_REQUIRED, "Medium risk requires OTP step-up authentication");
        return new DecisionResult(DecisionType.DENY, RequestStatus.DENIED, "High risk access request");
    }
}
