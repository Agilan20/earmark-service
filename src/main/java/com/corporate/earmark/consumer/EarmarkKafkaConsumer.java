package com.corporate.earmark.consumer;

import com.corporate.earmark.model.common.EarmarkHeader;
import com.corporate.earmark.service.EarmarkProcessingService;
import com.corporate.earmark.service.KafkaProducerService;
import com.corporate.earmark.repository.EarmarkOutboundRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Slf4j
public class EarmarkKafkaConsumer {
    
    private final EarmarkProcessingService processingService;
    private final KafkaProducerService producerService;
    private final EarmarkOutboundRepository outboundRepository;
    private final ObjectMapper objectMapper;
    
    public EarmarkKafkaConsumer(
            EarmarkProcessingService processingService,
            KafkaProducerService producerService,
            EarmarkOutboundRepository outboundRepository) {
        this.processingService = processingService;
        this.producerService = producerService;
        this.outboundRepository = outboundRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    @KafkaListener(topics = "${earmark.kafka.partners.partner-a.topic}", 
                   groupId = "earmark-consumer-group",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consumePartnerA(@Payload String message,
                               @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                               @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                               @Header(KafkaHeaders.OFFSET) long offset,
                               Acknowledgment acknowledgment) {
        processMessage(message, "PARTNER-A", topic, partition, offset, acknowledgment);
    }
    
    @KafkaListener(topics = "${earmark.kafka.partners.partner-b.topic}", 
                   groupId = "earmark-consumer-group",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consumePartnerB(@Payload String message,
                               @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                               @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                               @Header(KafkaHeaders.OFFSET) long offset,
                               Acknowledgment acknowledgment) {
        processMessage(message, "PARTNER-B", topic, partition, offset, acknowledgment);
    }
    
    @KafkaListener(topics = "${earmark.kafka.partners.partner-c.topic}", 
                   groupId = "earmark-consumer-group",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consumePartnerC(@Payload String message,
                               @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                               @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                               @Header(KafkaHeaders.OFFSET) long offset,
                               Acknowledgment acknowledgment) {
        processMessage(message, "PARTNER-C", topic, partition, offset, acknowledgment);
    }
    
    private void processMessage(String message, String partnerId, String topic, 
                               int partition, long offset, Acknowledgment acknowledgment) {
        try {
            log.info("Received message from {} on topic {} partition {} offset {}", 
                    partnerId, topic, partition, offset);
            
            // Extract partner ID from message header
            String actualPartnerId = extractPartnerIdFromMessage(message);
            if (actualPartnerId == null) {
                actualPartnerId = partnerId;
            }
            
            // Process inbound transaction
            processingService.processInboundTransaction(message, actualPartnerId);
            
            log.info("Successfully processed message from {}", actualPartnerId);
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            log.error("Error processing message from {} on topic {} partition {} offset {}", 
                    partnerId, topic, partition, offset, e);
            // In production, you might want to send to a dead letter queue
            // For now, we'll acknowledge to prevent blocking
            acknowledgment.acknowledge();
        }
    }
    
    private String extractPartnerIdFromMessage(String message) {
        try {
            var node = objectMapper.readTree(message);
            var headerNode = node.get("header");
            if (headerNode != null && headerNode.has("partnerId")) {
                return headerNode.get("partnerId").asText();
            }
        } catch (Exception e) {
            log.warn("Could not extract partner ID from message", e);
        }
        return null;
    }
}


