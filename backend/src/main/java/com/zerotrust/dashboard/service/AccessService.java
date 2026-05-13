package com.zerotrust.dashboard.service;
import com.zerotrust.dashboard.dto.Requests.*;
import com.zerotrust.dashboard.model.entity.*;
import com.zerotrust.dashboard.model.enums.*;
import com.zerotrust.dashboard.repository.*;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
@Service
public class AccessService {
    private final UserRepository users; private final DeviceRepository devices; private final ProtectedResourceRepository resources;
    private final AccessRequestRepository requests; private final AlertRepository alerts; private final AuditService audit;
    private final RiskScoringService riskScoring; private final DecisionEngineService decisionEngine;
    public AccessService(UserRepository users, DeviceRepository devices, ProtectedResourceRepository resources, AccessRequestRepository requests,
                         AlertRepository alerts, AuditService audit, RiskScoringService riskScoring, DecisionEngineService decisionEngine){
        this.users=users; this.devices=devices; this.resources=resources; this.requests=requests; this.alerts=alerts; this.audit=audit;
        this.riskScoring=riskScoring; this.decisionEngine=decisionEngine;
    }
    public AccessRequest requestAccess(String email, AccessRequestDto dto){
        User user=users.findByEmail(email).orElseThrow();
        Device device=devices.findById(dto.deviceId()).orElseThrow();
        ProtectedResource resource=resources.findById(dto.resourceId()).orElseThrow();
        RiskResult risk=riskScoring.calculate(user,device,resource);
        DecisionResult decision=decisionEngine.decide(user,device,resource,risk);
        AccessRequest ar=AccessRequest.builder().user(user).device(device).resource(resource).ipAddress(dto.ipAddress())
            .riskScore(risk.score()).riskLevel(risk.level()).decision(decision.decision()).status(decision.status())
            .reason(decision.reason()+" | "+risk.explanation()).requestedAt(LocalDateTime.now()).build();
        if(decision.decision()==DecisionType.STEP_UP_AUTH){
            ar.setOtpCode(String.valueOf(100000 + new SecureRandom().nextInt(900000)));
            ar.setOtpExpiresAt(LocalDateTime.now().plusMinutes(5));
        }
        ar=requests.save(ar);
        audit.log(email,"ACCESS_REQUEST",resource.getName(),dto.ipAddress(),risk.score(),decision.decision().name(),ar.getReason());
        if(risk.score() > 70 || decision.decision()==DecisionType.DENY){
            AlertSeverity sev = risk.score() > 90 ? AlertSeverity.CRITICAL : AlertSeverity.HIGH;
            alerts.save(Alert.builder().title("Suspicious access attempt").message(ar.getReason()).severity(sev)
                .status(AlertStatus.OPEN).user(user).accessRequest(ar).createdAt(LocalDateTime.now()).build());
        }
        return ar;
    }
    public AccessRequest verifyOtp(String email, OtpVerifyRequest dto){
        AccessRequest ar=requests.findById(dto.accessRequestId()).orElseThrow();
        if(!ar.getUser().getEmail().equals(email)) throw new RuntimeException("Not your request");
        if(ar.getOtpCode()!=null && ar.getOtpCode().equals(dto.otpCode()) && LocalDateTime.now().isBefore(ar.getOtpExpiresAt())){
            ar.setDecision(DecisionType.ALLOW); ar.setStatus(RequestStatus.ALLOWED); ar.setReason(ar.getReason()+" | OTP verified.");
            audit.log(email,"OTP_VERIFIED",ar.getResource().getName(),ar.getIpAddress(),ar.getRiskScore(),"ALLOW","Step-up authentication passed");
        } else {
            ar.setDecision(DecisionType.DENY); ar.setStatus(RequestStatus.DENIED); ar.setReason(ar.getReason()+" | OTP failed/expired.");
            audit.log(email,"OTP_FAILED",ar.getResource().getName(),ar.getIpAddress(),ar.getRiskScore(),"DENY","Step-up authentication failed");
        }
        return requests.save(ar);
    }
}
