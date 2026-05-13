package com.zerotrust.dashboard.repository;
import com.zerotrust.dashboard.model.entity.ProtectedResource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProtectedResourceRepository extends JpaRepository<ProtectedResource, Long> {

}
