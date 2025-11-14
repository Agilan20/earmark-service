package com.corporate.earmark.service;

import com.corporate.earmark.entity.EarmarkOutbound;
import com.corporate.earmark.repository.EarmarkOutboundRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class EarmarkScheduledService {
    
    private final EarmarkOutboundRepository outboundRepository;
    private final KafkaProducerService producerService;
    
    public EarmarkScheduledService(
            EarmarkOutboundRepository outboundRepository,
            KafkaProducerService producerService) {
        this.outboundRepository = outboundRepository;
        this.producerService = producerService;
    }
    
    @Scheduled(fixedRate = 30000) // Run every 30 seconds
    @Transactional
    public void sendProcessedMessagesToPartners() {
        try {
            log.debug("Checking for processed messages to send to partners");
            
            List<EarmarkOutbound> processedNotSent = outboundRepository.findProcessedNotSent();
            
            if (processedNotSent.isEmpty()) {
                log.debug("No processed messages found to send");
                return;
            }
            
            log.info("Found {} processed messages to send to partners", processedNotSent.size());
            
            for (EarmarkOutbound outbound : processedNotSent) {
                try {
                    producerService.sendToPartner(outbound);
                    log.info("Sent processed message to partner {} for transaction {}", 
                            outbound.getPartnerId(), outbound.getTransactionId());
                } catch (Exception e) {
                    log.error("Error sending message to partner {} for transaction {}", 
                            outbound.getPartnerId(), outbound.getTransactionId(), e);
                }
            }
        } catch (Exception e) {
            log.error("Error in scheduled task to send processed messages", e);
        }
    }
}


