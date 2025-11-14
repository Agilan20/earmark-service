package com.corporate.earmark.controller;

import com.corporate.earmark.entity.EarmarkInbound;
import com.corporate.earmark.entity.EarmarkOutbound;
import com.corporate.earmark.repository.EarmarkInboundRepository;
import com.corporate.earmark.repository.EarmarkOutboundRepository;
import com.corporate.earmark.service.EarmarkProcessingService;
import com.corporate.earmark.service.KafkaProducerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/earmark")
@Slf4j
public class EarmarkController {
    
    private final EarmarkProcessingService processingService;
    private final KafkaProducerService producerService;
    private final EarmarkInboundRepository inboundRepository;
    private final EarmarkOutboundRepository outboundRepository;
    
    public EarmarkController(
            EarmarkProcessingService processingService,
            KafkaProducerService producerService,
            EarmarkInboundRepository inboundRepository,
            EarmarkOutboundRepository outboundRepository) {
        this.processingService = processingService;
        this.producerService = producerService;
        this.inboundRepository = inboundRepository;
        this.outboundRepository = outboundRepository;
    }
    
    @PostMapping("/process-downstream/{outboundId}")
    public ResponseEntity<String> processDownstreamResponse(
            @PathVariable Long outboundId,
            @RequestBody String processedXmlPayload,
            @RequestParam(defaultValue = "DOWNSTREAM_SYSTEM") String processedBySystem) {
        try {
            processingService.processDownstreamResponse(outboundId, processedXmlPayload, processedBySystem);
            return ResponseEntity.ok("Downstream response processed successfully");
        } catch (Exception e) {
            log.error("Error processing downstream response", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/inbound/{id}")
    public ResponseEntity<EarmarkInbound> getInbound(@PathVariable Long id) {
        Optional<EarmarkInbound> inbound = inboundRepository.findById(id);
        return inbound.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/outbound/{id}")
    public ResponseEntity<EarmarkOutbound> getOutbound(@PathVariable Long id) {
        Optional<EarmarkOutbound> outbound = outboundRepository.findById(id);
        return outbound.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/inbound/partner/{partnerId}")
    public ResponseEntity<List<EarmarkInbound>> getInboundByPartner(@PathVariable String partnerId) {
        List<EarmarkInbound> inboundList = inboundRepository.findByPartnerIdAndStatus(partnerId, "PROCESSED");
        return ResponseEntity.ok(inboundList);
    }
    
    @GetMapping("/outbound/partner/{partnerId}/pending")
    public ResponseEntity<List<EarmarkOutbound>> getPendingOutboundByPartner(@PathVariable String partnerId) {
        List<EarmarkOutbound> outboundList = outboundRepository.findProcessedNotSentByPartner(partnerId);
        return ResponseEntity.ok(outboundList);
    }
    
    @PostMapping("/outbound/{id}/send")
    public ResponseEntity<String> sendToPartner(@PathVariable Long id) {
        try {
            Optional<EarmarkOutbound> outboundOpt = outboundRepository.findById(id);
            if (outboundOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            EarmarkOutbound outbound = outboundOpt.get();
            if (!"PROCESSED".equals(outbound.getStatus())) {
                return ResponseEntity.badRequest()
                        .body("Outbound record is not in PROCESSED status");
            }
            
            producerService.sendToPartner(outbound);
            return ResponseEntity.ok("Message sent to partner successfully");
        } catch (Exception e) {
            log.error("Error sending message to partner", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Earmark Service is running");
    }
}


