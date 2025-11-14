package com.corporate.earmark.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "EARMARK_INBOUND", indexes = {
    @Index(name = "IDX_INBOUND_PARTNER_TXN", columnList = "PARTNER_ID, TRANSACTION_ID"),
    @Index(name = "IDX_INBOUND_CORRELATION", columnList = "CORRELATION_ID"),
    @Index(name = "IDX_INBOUND_STATUS", columnList = "STATUS"),
    @Index(name = "IDX_INBOUND_CREATED", columnList = "CREATED_DATE")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarmarkInbound {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "EARMARK_INBOUND_SEQ")
    @SequenceGenerator(name = "EARMARK_INBOUND_SEQ", sequenceName = "EARMARK_INBOUND_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "PARTNER_ID", nullable = false, length = 50)
    private String partnerId;
    
    @Column(name = "TRANSACTION_ID", nullable = false, length = 100)
    private String transactionId;
    
    @Column(name = "CORRELATION_ID", nullable = false, length = 100)
    private String correlationId;
    
    @Column(name = "MESSAGE_TYPE", nullable = false, length = 20)
    private String messageType; // CREATE or CLOSE
    
    @Column(name = "JSON_PAYLOAD", nullable = false, columnDefinition = "CLOB")
    private String jsonPayload;
    
    @Column(name = "XML_PAYLOAD", nullable = false, columnDefinition = "CLOB")
    private String xmlPayload;
    
    @Column(name = "STATUS", nullable = false, length = 50)
    private String status; // RECEIVED, PROCESSED, FAILED
    
    @Column(name = "ERROR_MESSAGE", columnDefinition = "CLOB")
    private String errorMessage;
    
    @Column(name = "CREATED_DATE", nullable = false)
    private LocalDateTime createdDate;
    
    @Column(name = "UPDATED_DATE")
    private LocalDateTime updatedDate;
    
    @Column(name = "PROCESSED_DATE")
    private LocalDateTime processedDate;
    
    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
        if (status == null) {
            status = "RECEIVED";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedDate = LocalDateTime.now();
    }
}


