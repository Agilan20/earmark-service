package com.corporate.earmark.service;

import com.corporate.earmark.entity.EarmarkOutbound;
import com.corporate.earmark.repository.EarmarkOutboundRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class KafkaProducerService {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final EarmarkOutboundRepository outboundRepository;
    private final Map<String, String> partnerTopicMap;
    
    @Value("${earmark.kafka.outbound-topic-prefix:earmark.outbound.}")
    private String outboundTopicPrefix;
    
    public KafkaProducerService(
            KafkaTemplate<String, String> kafkaTemplate,
            EarmarkOutboundRepository outboundRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.outboundRepository = outboundRepository;
        this.partnerTopicMap = new HashMap<>();
        initializePartnerTopics();
    }
    
    private void initializePartnerTopics() {
        partnerTopicMap.put("PARTNER-A", "earmark.outbound.partner-a");
        partnerTopicMap.put("PARTNER_A", "earmark.outbound.partner-a");
        partnerTopicMap.put("PARTNER-B", "earmark.outbound.partner-b");
        partnerTopicMap.put("PARTNER_B", "earmark.outbound.partner-b");
        partnerTopicMap.put("PARTNER-C", "earmark.outbound.partner-c");
        partnerTopicMap.put("PARTNER_C", "earmark.outbound.partner-c");
    }
    
    @Transactional
    public void sendToPartner(EarmarkOutbound outbound) {
        try {
            String topic = getTopicForPartner(outbound.getPartnerId());
            String key = outbound.getCorrelationId();
            String payload = outbound.getJsonPayload();
            
            log.info("Sending message to partner {} on topic {} with correlation ID: {}", 
                    outbound.getPartnerId(), topic, key);
            
            ListenableFuture<SendResult<String, String>> future = 
                    kafkaTemplate.send(topic, key, payload);
            
            future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
                @Override
                public void onSuccess(SendResult<String, String> result) {
                    log.info("Successfully sent message to partner {} with offset: {}", 
                            outbound.getPartnerId(), 
                            result.getRecordMetadata().offset());
                    
                    outbound.setSentToPartner("Y");
                    outbound.setSentDate(LocalDateTime.now());
                    outbound.setKafkaTopic(topic);
                    outbound.setKafkaPartition(result.getRecordMetadata().partition());
                    outbound.setKafkaOffset(result.getRecordMetadata().offset());
                    outbound.setStatus("SENT");
                    outboundRepository.save(outbound);
                }
                
                @Override
                public void onFailure(Throwable ex) {
                    log.error("Failed to send message to partner {}", outbound.getPartnerId(), ex);
                    
                    outbound.setStatus("FAILED");
                    outbound.setErrorMessage(ex.getMessage());
                    outbound.setRetryCount(outbound.getRetryCount() + 1);
                    outboundRepository.save(outbound);
                }
            });
        } catch (Exception e) {
            log.error("Error sending message to partner {}", outbound.getPartnerId(), e);
            outbound.setStatus("FAILED");
            outbound.setErrorMessage(e.getMessage());
            outboundRepository.save(outbound);
            throw new RuntimeException("Failed to send message to partner", e);
        }
    }
    
    private String getTopicForPartner(String partnerId) {
        String topic = partnerTopicMap.get(partnerId.toUpperCase());
        if (topic == null) {
            topic = outboundTopicPrefix + partnerId.toLowerCase();
        }
        return topic;
    }
}


