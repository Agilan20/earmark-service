package com.corporate.earmark.model.partnerc;

import com.corporate.earmark.model.common.EarmarkHeader;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCTransaction {
    
    @Valid
    @NotNull(message = "Header is required")
    @JsonProperty("header")
    private EarmarkHeader header;
    
    @NotBlank(message = "Merchant ID is required")
    @JsonProperty("merchantId")
    private String merchantId;
    
    @NotBlank(message = "Merchant Name is required")
    @JsonProperty("merchantName")
    private String merchantName;
    
    @NotBlank(message = "Merchant Category Code is required")
    @JsonProperty("merchantCategoryCode")
    private String merchantCategoryCode;
    
    @NotBlank(message = "Payment Method is required")
    @JsonProperty("paymentMethod")
    private String paymentMethod;
    
    @NotBlank(message = "Payment Instrument is required")
    @JsonProperty("paymentInstrument")
    private String paymentInstrument;
    
    @NotBlank(message = "Card Number (masked) is required")
    @JsonProperty("cardNumberMasked")
    private String cardNumberMasked;
    
    @NotBlank(message = "Card Type is required")
    @JsonProperty("cardType")
    private String cardType;
    
    @NotNull(message = "Payment Amount is required")
    @JsonProperty("paymentAmount")
    private BigDecimal paymentAmount;
    
    @NotBlank(message = "Payment Currency is required")
    @JsonProperty("paymentCurrency")
    private String paymentCurrency;
    
    @NotNull(message = "Authorization Amount is required")
    @JsonProperty("authorizationAmount")
    private BigDecimal authorizationAmount;
    
    @NotBlank(message = "Authorization Code is required")
    @JsonProperty("authorizationCode")
    private String authorizationCode;
    
    @NotNull(message = "Authorization Date is required")
    @JsonProperty("authorizationDate")
    private LocalDateTime authorizationDate;
    
    @NotBlank(message = "Transaction ID is required")
    @JsonProperty("transactionId")
    private String transactionId;
    
    @NotBlank(message = "Terminal ID is required")
    @JsonProperty("terminalId")
    private String terminalId;
    
    @NotBlank(message = "Earmark Reason is required")
    @JsonProperty("earmarkReason")
    private String earmarkReason;
    
    @NotBlank(message = "Earmark Sub-Reason is required")
    @JsonProperty("earmarkSubReason")
    private String earmarkSubReason;
    
    @NotBlank(message = "Risk Level is required")
    @JsonProperty("riskLevel")
    private String riskLevel;
    
    @JsonProperty("riskScore")
    private BigDecimal riskScore;
    
    @NotBlank(message = "Fraud Check Status is required")
    @JsonProperty("fraudCheckStatus")
    private String fraudCheckStatus;
    
    @JsonProperty("fraudCheckNotes")
    private String fraudCheckNotes;
    
    @NotBlank(message = "Channel is required")
    @JsonProperty("channel")
    private String channel;
    
    @NotBlank(message = "Transaction Status is required")
    @JsonProperty("transactionStatus")
    private String transactionStatus;
    
    @JsonProperty("reversalIndicator")
    private String reversalIndicator;
    
    @JsonProperty("originalTransactionRef")
    private String originalTransactionRef;
}


