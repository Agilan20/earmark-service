package com.corporate.earmark.repository;

import com.corporate.earmark.entity.EarmarkInbound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EarmarkInboundRepository extends JpaRepository<EarmarkInbound, Long> {
    
    Optional<EarmarkInbound> findByPartnerIdAndTransactionId(String partnerId, String transactionId);
    
    Optional<EarmarkInbound> findByCorrelationId(String correlationId);
    
    List<EarmarkInbound> findByStatus(String status);
    
    List<EarmarkInbound> findByPartnerIdAndStatus(String partnerId, String status);
    
    @Query("SELECT e FROM EarmarkInbound e WHERE e.status = :status AND e.createdDate >= :fromDate")
    List<EarmarkInbound> findPendingByDate(@Param("status") String status, @Param("fromDate") LocalDateTime fromDate);
}


