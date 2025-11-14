# Earmark Service - Corporate Partner Transaction Management

A comprehensive Spring Boot application for managing earmark transactions (CREATE and CLOSE) for corporate partners. The system receives transactions via Kafka, converts JSON to XML, stores them in Oracle DB, processes them through downstream systems, and sends responses back to partners via Kafka.

## Architecture Overview

1. **Inbound Flow**: Partners send transactions (JSON) → Kafka Consumer → JSON to XML conversion → Store in Inbound & Outbound tables
2. **Processing Flow**: Downstream systems process XML from Outbound table → Update Outbound table with processed data
3. **Outbound Flow**: Scheduled job picks processed records → Convert XML to JSON → Send to partners via Kafka

## Features

- **Multi-Partner Support**: Three different partners (Partner-A, Partner-B, Partner-C) with distinct payload structures
- **Kafka Integration**: Consumer for receiving transactions and Producer for sending responses
- **JSON/XML Conversion**: Automatic conversion between JSON and XML formats
- **Oracle DB Integration**: Inbound and Outbound tables with proper indexing
- **Scheduled Processing**: Automatic sending of processed messages to partners
- **REST API**: Manual operations and monitoring endpoints

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Kafka
- Spring Data JPA
- Oracle Database
- Jackson (JSON/XML processing)
- Lombok

## Database Schema

### EARMARK_INBOUND
Stores incoming transactions from partners with both JSON and XML payloads.

### EARMARK_OUTBOUND
Stores transactions after processing, ready to be sent back to partners.

## Partner Payload Structures

### Partner-A
- Account-based transactions with business unit, department, cost center, project codes
- 20+ fields including account details, transaction amounts, approval information

### Partner-B
- Client-based transactions with banking details (IBAN, BIC)
- 20+ fields including client information, currency conversion, compliance flags

### Partner-C
- Merchant/payment-based transactions with card details
- 20+ fields including payment information, authorization codes, fraud checks

## Configuration

### application.yml
- Kafka bootstrap servers
- Oracle database connection
- Partner-specific Kafka topics
- Logging configuration

### Environment Variables
- `DB_USERNAME`: Oracle database username
- `DB_PASSWORD`: Oracle database password
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka broker addresses

## Setup Instructions

1. **Database Setup**
   ```sql
   -- Run the SQL script to create tables and sequences
   -- src/main/resources/db/migration/create_tables.sql
   ```

2. **Kafka Topics**
   Create the following topics:
   - `earmark.inbound.partner-a`
   - `earmark.inbound.partner-b`
   - `earmark.inbound.partner-c`
   - `earmark.outbound.partner-a`
   - `earmark.outbound.partner-b`
   - `earmark.outbound.partner-c`

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## API Endpoints

- `GET /api/earmark/health` - Health check
- `GET /api/earmark/inbound/{id}` - Get inbound transaction by ID
- `GET /api/earmark/outbound/{id}` - Get outbound transaction by ID
- `GET /api/earmark/inbound/partner/{partnerId}` - Get processed transactions by partner
- `GET /api/earmark/outbound/partner/{partnerId}/pending` - Get pending outbound transactions
- `POST /api/earmark/process-downstream/{outboundId}` - Simulate downstream processing
- `POST /api/earmark/outbound/{id}/send` - Manually send message to partner

## Kafka Message Format

### Inbound (from Partners)
```json
{
  "header": {
    "partnerId": "PARTNER-A",
    "transactionId": "TXN-12345",
    "messageType": "CREATE",
    "timestamp": "2024-01-15T10:30:00",
    "correlationId": "CORR-12345",
    "sourceSystem": "PARTNER_SYSTEM",
    "version": "1.0",
    "priority": "HIGH"
  },
  "accountNumber": "...",
  "transactionAmount": 1000.00,
  ...
}
```

### Outbound (to Partners)
Same structure, but sent after downstream processing.

## Processing Flow

1. Partner sends transaction via Kafka (JSON)
2. Consumer receives and processes message
3. JSON converted to XML
4. Stored in EARMARK_INBOUND and EARMARK_OUTBOUND tables
5. Downstream system processes XML from EARMARK_OUTBOUND
6. EARMARK_OUTBOUND updated with processed XML
7. Scheduled job converts XML to JSON and sends to partner via Kafka

## Error Handling

- Failed transactions are marked with status "FAILED"
- Error messages stored in ERROR_MESSAGE column
- Retry mechanism with RETRY_COUNT tracking
- Dead letter queue support (can be configured)

## Monitoring

- Check transaction status via REST API
- Monitor Kafka consumer lag
- Review database records for processing status
- Scheduled job logs for outbound message sending

## Development Notes

- Uses manual Kafka acknowledgment for reliability
- Transaction management for data consistency
- Comprehensive logging for debugging
- Indexed database tables for performance
- Support for concurrent processing


