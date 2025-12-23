package com.csis231.api.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import  java.util.List;


public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {


        List<AuditLog> findByEntityNameAndEntityId(String entityName, Long entityId);

        List<AuditLog> findByUserId(Long userId);


}