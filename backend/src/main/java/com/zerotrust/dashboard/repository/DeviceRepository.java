package com.zerotrust.dashboard.repository;
import com.zerotrust.dashboard.model.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByOwnerId(Long ownerId);
}
