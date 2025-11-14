package com.corporate.earmark.service;

import com.corporate.earmark.entity.EarmarkInbound;
import com.corporate.earmark.entity.EarmarkOutbound;
import com.corporate.earmark.model.common.EarmarkHeader;
import com.corporate.earmark.repository.EarmarkInboundRepository;
import com.corporate.earmark.repository.EarmarkOutboundRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class EarmarkProcessingService {
    
    private final EarmarkInboundRepository inboundRepository;
    private final EarmarkOutboundRepository outboundRepository;
    private final XmlConversionService xmlConversionService;
    private final ObjectMapper objectMapper;
    
    public EarmarkProcessingService(
            EarmarkInboundRepository inboundRepository,
            EarmarkOutboundRepository outboundRepository,
            XmlConversionService xmlConversionService) {
        this.inboundRepository = inboundRepository;
        this.outboundRepository = outboundRepository;
        this.xmlConversionService = xmlConversionService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    @Transactional
    public EarmarkInbound processInboundTransaction(String jsonPayload, String partnerId) {
        try {
            log.info("Processing inbound transaction for partner: {}", partnerId);
            
            // Parse header to get transaction details
            EarmarkHeader header = extractHeader(jsonPayload);
            
            // Check for duplicate
            Optional<EarmarkInbound> existing = inboundRepository
                    .findByPartnerIdAndTransactionId(header.getPartnerId(), header.getTransactionId());
            
            if (existing.isPresent()) {
                log.warn("Duplicate transaction detected: Partner={}, TransactionId={}", 
                        header.getPartnerId(), header.getTransactionId());
                throw new RuntimeException("Duplicate transaction");
            }
            
            // Convert JSON to XML
            String xmlPayload = xmlConversionService.convertJsonToXml(jsonPayload, partnerId);
            
            // Save to inbound table
            EarmarkInbound inbound = EarmarkInbound.builder()
                    .partnerId(header.getPartnerId())
                    .transactionId(header.getTransactionId())
                    .correlationId(header.getCorrelationId())
                    .messageType(header.getMessageType())
                    .jsonPayload(jsonPayload)
                    .xmlPayload(xmlPayload)
                    .status("RECEIVED")
                    .createdDate(LocalDateTime.now())
                    .build();
            
            inbound = inboundRepository.save(inbound);
            log.info("Saved inbound transaction with ID: {}", inbound.getId());
            
            // Create outbound record
            EarmarkOutbound outbound = EarmarkOutbound.builder()
                    .inboundId(inbound.getId())
                    .partnerId(header.getPartnerId())
                    .transactionId(header.getTransactionId())
                    .correlationId(header.getCorrelationId())
                    .messageType(header.getMessageType())
                    .xmlPayload(xmlPayload)
                    .jsonPayload("") // Will be populated after downstream processing
                    .status("PENDING")
                    .sentToPartner("N")
                    .createdDate(LocalDateTime.now())
                    .retryCount(0)
                    .build();
            
            outboundRepository.save(outbound);
            log.info("Created outbound record for transaction ID: {}", header.getTransactionId());
            
            // Update inbound status
            inbound.setStatus("PROCESSED");
            inbound.setProcessedDate(LocalDateTime.now());
            inboundRepository.save(inbound);
            
            return inbound;
        } catch (Exception e) {
            log.error("Error processing inbound transaction for partner: {}", partnerId, e);
            throw new RuntimeException("Failed to process inbound transaction", e);
        }
    }
    
    @Transactional
    public void processDownstreamResponse(Long outboundId, String processedXmlPayload, String processedBySystem) {
        try {
            log.info("Processing downstream response for outbound ID: {}", outboundId);
            
            Optional<EarmarkOutbound> outboundOpt = outboundRepository.findById(outboundId);
            if (outboundOpt.isEmpty()) {
                throw new RuntimeException("Outbound record not found: " + outboundId);
            }
            
            EarmarkOutbound outbound = outboundOpt.get();
            
            // Convert XML to JSON for sending back to partner
            String jsonPayload = xmlConversionService.convertXmlToJson(processedXmlPayload, outbound.getPartnerId());
            
            outbound.setXmlPayload(processedXmlPayload);
            outbound.setJsonPayload(jsonPayload);
            outbound.setStatus("PROCESSED");
            outbound.setProcessedBySystem(processedBySystem);
            outbound.setProcessedDate(LocalDateTime.now());
            
            outboundRepository.save(outbound);
            log.info("Updated outbound record ID: {} with processed data", outboundId);
        } catch (Exception e) {
            log.error("Error processing downstream response for outbound ID: {}", outboundId, e);
            throw new RuntimeException("Failed to process downstream response", e);
        }
    }
    
    private EarmarkHeader extractHeader(String jsonPayload) {
        try {
            var node = objectMapper.readTree(jsonPayload);
            var headerNode = node.get("header");
            return objectMapper.treeToValue(headerNode, EarmarkHeader.class);
        } catch (Exception e) {
            log.error("Error extracting header from JSON payload", e);
            throw new RuntimeException("Failed to extract header", e);
        }
    }
}


