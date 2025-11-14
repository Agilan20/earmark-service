package com.corporate.earmark.model.partnera;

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
public class PartnerATransaction {
    
    @Valid
    @NotNull(message = "Header is required")
    @JsonProperty("header")
    private EarmarkHeader header;
    
    @NotBlank(message = "Account Number is required")
    @JsonProperty("accountNumber")
    private String accountNumber;
    
    @NotBlank(message = "Account Holder Name is required")
    @JsonProperty("accountHolderName")
    private String accountHolderName;
    
    @NotBlank(message = "Account Type is required")
    @JsonProperty("accountType")
    private String accountType;
    
    @NotNull(message = "Transaction Amount is required")
    @JsonProperty("transactionAmount")
    private BigDecimal transactionAmount;
    
    @NotBlank(message = "Currency Code is required")
    @JsonProperty("currencyCode")
    private String currencyCode;
    
    @NotNull(message = "Transaction Date is required")
    @JsonProperty("transactionDate")
    private LocalDate transactionDate;
    
    @NotBlank(message = "Transaction Reference is required")
    @JsonProperty("transactionReference")
    private String transactionReference;
    
    @NotBlank(message = "Earmark Type is required")
    @JsonProperty("earmarkType")
    private String earmarkType;
    
    @NotBlank(message = "Earmark Category is required")
    @JsonProperty("earmarkCategory")
    private String earmarkCategory;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("memo")
    private String memo;
    
    @NotBlank(message = "Business Unit is required")
    @JsonProperty("businessUnit")
    private String businessUnit;
    
    @NotBlank(message = "Department Code is required")
    @JsonProperty("departmentCode")
    private String departmentCode;
    
    @NotBlank(message = "Cost Center is required")
    @JsonProperty("costCenter")
    private String costCenter;
    
    @NotBlank(message = "Project Code is required")
    @JsonProperty("projectCode")
    private String projectCode;
    
    @JsonProperty("approvalNumber")
    private String approvalNumber;
    
    @JsonProperty("approverId")
    private String approverId;
    
    @JsonProperty("approvalDate")
    private LocalDateTime approvalDate;
    
    @NotBlank(message = "Status is required")
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("externalReference")
    private String externalReference;
    
    @JsonProperty("metadata")
    private String metadata;
}


