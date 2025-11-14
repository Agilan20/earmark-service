package com.corporate.earmark.repository;

import com.corporate.earmark.entity.EarmarkOutbound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EarmarkOutboundRepository extends JpaRepository<EarmarkOutbound, Long> {
    
    Optional<EarmarkOutbound> findByPartnerIdAndTransactionId(String partnerId, String transactionId);
    
    Optional<EarmarkOutbound> findByCorrelationId(String correlationId);
    
    List<EarmarkOutbound> findByStatus(String status);
    
    List<EarmarkOutbound> findBySentToPartner(String sentToPartner);
    
    @Query("SELECT e FROM EarmarkOutbound e WHERE e.status = 'PROCESSED' AND e.sentToPartner = 'N'")
    List<EarmarkOutbound> findProcessedNotSent();
    
    @Query("SELECT e FROM EarmarkOutbound e WHERE e.partnerId = :partnerId AND e.status = 'PROCESSED' AND e.sentToPartner = 'N'")
    List<EarmarkOutbound> findProcessedNotSentByPartner(@Param("partnerId") String partnerId);
    
    @Query("SELECT e FROM EarmarkOutbound e WHERE e.processedDate >= :fromDate AND e.processedDate <= :toDate")
    List<EarmarkOutbound> findByProcessedDateRange(@Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate);
}


