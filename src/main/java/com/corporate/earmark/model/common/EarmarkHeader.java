package com.corporate.earmark.model.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarmarkHeader {
    
    @NotBlank(message = "Partner ID is required")
    @JsonProperty("partnerId")
    private String partnerId;
    
    @NotBlank(message = "Transaction ID is required")
    @JsonProperty("transactionId")
    private String transactionId;
    
    @NotBlank(message = "Message Type is required")
    @JsonProperty("messageType")
    private String messageType; // CREATE or CLOSE
    
    @NotNull(message = "Timestamp is required")
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @NotBlank(message = "Correlation ID is required")
    @JsonProperty("correlationId")
    private String correlationId;
    
    @NotBlank(message = "Source System is required")
    @JsonProperty("sourceSystem")
    private String sourceSystem;
    
    @JsonProperty("version")
    private String version;
    
    @JsonProperty("priority")
    private String priority;
}


