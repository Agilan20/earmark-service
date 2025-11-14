package com.corporate.earmark.service;

import com.corporate.earmark.model.common.EarmarkHeader;
import com.corporate.earmark.model.partnera.PartnerATransaction;
import com.corporate.earmark.model.partnerb.PartnerBTransaction;
import com.corporate.earmark.model.partnerc.PartnerCTransaction;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class XmlConversionService {
    
    private final ObjectMapper jsonMapper;
    private final XmlMapper xmlMapper;
    
    public XmlConversionService() {
        this.jsonMapper = new ObjectMapper();
        this.jsonMapper.registerModule(new JavaTimeModule());
        
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.registerModule(new JavaTimeModule());
    }
    
    public String convertToXml(Object transaction, String partnerId) {
        try {
            String xml = xmlMapper.writerWithDefaultPrettyPrinter()
                    .withRootName("EarmarkTransaction")
                    .writeValueAsString(transaction);
            
            log.debug("Converted transaction to XML for partner: {}", partnerId);
            return xml;
        } catch (Exception e) {
            log.error("Error converting transaction to XML for partner: {}", partnerId, e);
            throw new RuntimeException("Failed to convert transaction to XML", e);
        }
    }
    
    public String convertJsonToXml(String jsonPayload, String partnerId) {
        try {
            Object transaction = parseJsonToTransaction(jsonPayload, partnerId);
            return convertToXml(transaction, partnerId);
        } catch (Exception e) {
            log.error("Error converting JSON to XML for partner: {}", partnerId, e);
            throw new RuntimeException("Failed to convert JSON to XML", e);
        }
    }
    
    public Object parseJsonToTransaction(String jsonPayload, String partnerId) {
        try {
            switch (partnerId.toUpperCase()) {
                case "PARTNER-A":
                case "PARTNER_A":
                    return jsonMapper.readValue(jsonPayload, PartnerATransaction.class);
                case "PARTNER-B":
                case "PARTNER_B":
                    return jsonMapper.readValue(jsonPayload, PartnerBTransaction.class);
                case "PARTNER-C":
                case "PARTNER_C":
                    return jsonMapper.readValue(jsonPayload, PartnerCTransaction.class);
                default:
                    throw new IllegalArgumentException("Unknown partner ID: " + partnerId);
            }
        } catch (Exception e) {
            log.error("Error parsing JSON for partner: {}", partnerId, e);
            throw new RuntimeException("Failed to parse JSON payload", e);
        }
    }
    
    public String convertXmlToJson(String xmlPayload, String partnerId) {
        try {
            Object transaction = xmlMapper.readValue(xmlPayload, Object.class);
            return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(transaction);
        } catch (Exception e) {
            log.error("Error converting XML to JSON for partner: {}", partnerId, e);
            throw new RuntimeException("Failed to convert XML to JSON", e);
        }
    }
}


