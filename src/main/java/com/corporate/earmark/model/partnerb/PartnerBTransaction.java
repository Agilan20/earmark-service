package com.corporate.earmark.model.partnerb;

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
public class PartnerBTransaction {
    
    @Valid
    @NotNull(message = "Header is required")
    @JsonProperty("header")
    private EarmarkHeader header;
    
    @NotBlank(message = "Client ID is required")
    @JsonProperty("clientId")
    private String clientId;
    
    @NotBlank(message = "Client Name is required")
    @JsonProperty("clientName")
    private String clientName;
    
    @NotBlank(message = "Client Tax ID is required")
    @JsonProperty("clientTaxId")
    private String clientTaxId;
    
    @NotBlank(message = "Bank Account IBAN is required")
    @JsonProperty("bankAccountIban")
    private String bankAccountIban;
    
    @NotBlank(message = "Bank Account BIC is required")
    @JsonProperty("bankAccountBic")
    private String bankAccountBic;
    
    @NotBlank(message = "Bank Name is required")
    @JsonProperty("bankName")
    private String bankName;
    
    @NotNull(message = "Earmark Amount is required")
    @JsonProperty("earmarkAmount")
    private BigDecimal earmarkAmount;
    
    @NotBlank(message = "Base Currency is required")
    @JsonProperty("baseCurrency")
    private String baseCurrency;
    
    @NotNull(message = "Exchange Rate is required")
    @JsonProperty("exchangeRate")
    private BigDecimal exchangeRate;
    
    @NotBlank(message = "Transaction Currency is required")
    @JsonProperty("transactionCurrency")
    private String transactionCurrency;
    
    @NotNull(message = "Value Date is required")
    @JsonProperty("valueDate")
    private LocalDate valueDate;
    
    @NotNull(message = "Settlement Date is required")
    @JsonProperty("settlementDate")
    private LocalDate settlementDate;
    
    @NotBlank(message = "Earmark Reference is required")
    @JsonProperty("earmarkReference")
    private String earmarkReference;
    
    @NotBlank(message = "Earmark Purpose is required")
    @JsonProperty("earmarkPurpose")
    private String earmarkPurpose;
    
    @NotBlank(message = "Earmark Sub-Purpose is required")
    @JsonProperty("earmarkSubPurpose")
    private String earmarkSubPurpose;
    
    @NotBlank(message = "Regulatory Code is required")
    @JsonProperty("regulatoryCode")
    private String regulatoryCode;
    
    @NotBlank(message = "Compliance Flag is required")
    @JsonProperty("complianceFlag")
    private String complianceFlag;
    
    @JsonProperty("complianceNotes")
    private String complianceNotes;
    
    @NotBlank(message = "Region Code is required")
    @JsonProperty("regionCode")
    private String regionCode;
    
    @NotBlank(message = "Country Code is required")
    @JsonProperty("countryCode")
    private String countryCode;
    
    @NotBlank(message = "Processing Status is required")
    @JsonProperty("processingStatus")
    private String processingStatus;
    
    @JsonProperty("processedBy")
    private String processedBy;
    
    @JsonProperty("processedAt")
    private LocalDateTime processedAt;
    
    @JsonProperty("additionalInfo")
    private String additionalInfo;
}


