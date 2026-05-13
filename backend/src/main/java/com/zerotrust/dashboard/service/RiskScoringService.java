package com.zerotrust.dashboard.service;
import com.zerotrust.dashboard.model.entity.*;
import com.zerotrust.dashboard.model.enums.*;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
record RiskResult(int score, String level, String explanation) {}
@Service
public class RiskScoringService {
    public RiskResult calculate(User user, Device device, ProtectedResource resource) {
        int score = 10;
        StringBuilder why = new StringBuilder("Base risk +10. ");
        if(user.getStatus()==UserStatus.BLOCKED){ score += 100; why.append("Blocked user +100. "); }
        if(device.getTrustStatus()==DeviceTrustStatus.BLOCKED){ score += 100; why.append("Blocked device +100. "); }
        if(device.getTrustStatus()==DeviceTrustStatus.UNTRUSTED){ score += 30; why.append("Untrusted device +30. "); }
        if(device.getTrustStatus()==DeviceTrustStatus.TRUSTED){ score -= 15; why.append("Trusted device -15. "); }
        if(user.getFailedLoginAttempts()>=3){ score += 20; why.append("Multiple failed logins +20. "); }
        switch(resource.getSensitivity()){
            case LOW -> { score += 5; why.append("Low resource +5. "); }
            case MEDIUM -> { score += 15; why.append("Medium resource +15. "); }
            case HIGH -> { score += 25; why.append("High resource +25. "); }
            case CRITICAL -> { score += 40; why.append("Critical resource +40. "); }
        }
        boolean roleAllowed = user.getRoles().stream().anyMatch(r -> resource.getAllowedRoles().contains(r.getName()));
        if(roleAllowed){ score -= 20; why.append("Role allowed -20. "); }
        else { score += 50; why.append("Role mismatch +50. "); }
        int hour = LocalTime.now().getHour();
        if(hour < 6 || hour > 22){ score += 15; why.append("Unusual time +15. "); }
        score = Math.max(0, Math.min(100, score));
        String level = score <= 30 ? "LOW" : score <= 70 ? "MEDIUM" : "HIGH";
        return new RiskResult(score, level, why.toString());
    }
}
