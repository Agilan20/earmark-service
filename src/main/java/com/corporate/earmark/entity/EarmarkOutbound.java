package com.corporate.earmark.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "EARMARK_OUTBOUND", indexes = {
    @Index(name = "IDX_OUTBOUND_PARTNER_TXN", columnList = "PARTNER_ID, TRANSACTION_ID"),
    @Index(name = "IDX_OUTBOUND_CORRELATION", columnList = "CORRELATION_ID"),
    @Index(name = "IDX_OUTBOUND_STATUS", columnList = "STATUS"),
    @Index(name = "IDX_OUTBOUND_PROCESSED", columnList = "PROCESSED_DATE"),
    @Index(name = "IDX_OUTBOUND_SENT", columnList = "SENT_TO_PARTNER")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarmarkOutbound {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "EARMARK_OUTBOUND_SEQ")
    @SequenceGenerator(name = "EARMARK_OUTBOUND_SEQ", sequenceName = "EARMARK_OUTBOUND_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "INBOUND_ID", nullable = false)
    private Long inboundId;
    
    @Column(name = "PARTNER_ID", nullable = false, length = 50)
    private String partnerId;
    
    @Column(name = "TRANSACTION_ID", nullable = false, length = 100)
    private String transactionId;
    
    @Column(name = "CORRELATION_ID", nullable = false, length = 100)
    private String correlationId;
    
    @Column(name = "MESSAGE_TYPE", nullable = false, length = 20)
    private String messageType;
    
    @Column(name = "XML_PAYLOAD", nullable = false, columnDefinition = "CLOB")
    private String xmlPayload;
    
    @Column(name = "JSON_PAYLOAD", nullable = false, columnDefinition = "CLOB")
    private String jsonPayload;
    
    @Column(name = "STATUS", nullable = false, length = 50)
    private String status; // PENDING, PROCESSED, SENT, FAILED
    
    @Column(name = "PROCESSED_BY_SYSTEM", length = 100)
    private String processedBySystem;
    
    @Column(name = "PROCESSED_DATE")
    private LocalDateTime processedDate;
    
    @Column(name = "SENT_TO_PARTNER", length = 1)
    private String sentToPartner; // Y or N
    
    @Column(name = "SENT_DATE")
    private LocalDateTime sentDate;
    
    @Column(name = "KAFKA_TOPIC", length = 200)
    private String kafkaTopic;
    
    @Column(name = "KAFKA_PARTITION")
    private Integer kafkaPartition;
    
    @Column(name = "KAFKA_OFFSET")
    private Long kafkaOffset;
    
    @Column(name = "ERROR_MESSAGE", columnDefinition = "CLOB")
    private String errorMessage;
    
    @Column(name = "RETRY_COUNT")
    private Integer retryCount;
    
    @Column(name = "CREATED_DATE", nullable = false)
    private LocalDateTime createdDate;
    
    @Column(name = "UPDATED_DATE")
    private LocalDateTime updatedDate;
    
    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
        if (status == null) {
            status = "PENDING";
        }
        if (sentToPartner == null) {
            sentToPartner = "N";
        }
        if (retryCount == null) {
            retryCount = 0;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedDate = LocalDateTime.now();
    }
}


