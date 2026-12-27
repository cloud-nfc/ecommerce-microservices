# Payment Service

The Payment Service is a Spring Boot microservice responsible for processing customer payment transactions within an e-commerce platform.

The service integrates with Marqeta's Sandbox environment to simulate real-world payment authorization workflows. It validates payment requests, submits authorization transactions to Marqeta, and returns approval or decline responses to the Order Service.

To ensure transaction integrity and prevent duplicate charges, the service implements the **Idempotency Pattern**, allowing payment requests to be safely retried without processing the same transaction multiple times.

The service listens on **port 8083** and persists payment transaction data in **MySQL**, which runs as a Docker container on **port 3326**.

## Responsibilities

The Payment Service is responsible for:

* Processing customer payment requests
* Integrating with Marqeta's payment platform
* Authorizing payment transactions
* Preventing duplicate payment processing
* Tracking payment transaction status
* Returning payment authorization results to downstream services
* Maintaining payment transaction history

## Payment Authorization Workflow

When an order reaches the payment stage:

1. The Order Service submits a payment authorization request.
2. The Payment Service constructs a transaction request using the provided payment information.
3. A card token is included in the request payload and sent to Marqeta.
4. Marqeta validates the token and evaluates the transaction.
5. Marqeta returns an approval or decline response.
6. The Payment Service records the transaction outcome and returns the result to the Order Service.

## Marqeta Integration

The service integrates with **Marqeta Sandbox** to simulate payment authorization processing.

Marqeta evaluates payment requests and may reject transactions for reasons such as:

* Invalid card token
* Expired card token
* Invalid transaction data
* Authorization failures

This integration provides a realistic payment processing workflow without requiring access to live payment networks.

## Idempotency

To protect against duplicate charges, the Payment Service implements the **Idempotency Pattern**.

Payment requests may be retried due to:

* Network interruptions
* Service timeouts
* Client retries
* User double-clicks
* Transient system failures

When the same idempotency key is received more than once, the service returns the original transaction result instead of processing a new payment request.

### Benefits

* Prevents duplicate customer charges
* Supports safe retry operations
* Improves resiliency in distributed systems
* Ensures payment consistency across services

## Transaction States

Typical payment transaction outcomes include:

### APPROVED

The transaction was successfully authorized by Marqeta.

### DECLINED

The transaction was rejected due to invalid payment information or authorization failure.

### FAILED

The transaction could not be processed due to a technical or system-related issue.

## Technology Stack

* Java
* Spring Boot
* Spring Data JPA
* MySQL
* Docker
* Maven
* OpenFeign
* Marqeta Sandbox API

## Database

The Payment Service uses MySQL to store:

* Payment transactions
* Authorization responses
* Transaction statuses
* Idempotency keys
* Payment timestamps
* External transaction references

## Service Configuration

| Component       | Port |
| --------------- | ---- |
| Payment Service | 8083 |
| MySQL           | 3326 |

## Payment Processing Flow

1. Order Service submits a payment request.
2. Payment Service validates the request.
3. Idempotency validation is performed.
4. Transaction is submitted to Marqeta.
5. Marqeta returns an authorization response.
6. Transaction details are persisted.
7. Authorization result is returned to the Order Service.

## Resiliency Considerations

The Payment Service is designed to support distributed system resiliency patterns, including:

* Idempotent transaction processing
* Safe request retries
* Persistent transaction tracking
* External payment provider integration
* Fault isolation between services

These capabilities help ensure reliable payment processing while preventing duplicate transaction execution.

## Microservice Ecosystem

This service is part of a larger e-commerce platform composed of multiple backend microservices:

* Product Service
* Order Service
* Inventory Service
* Notification Service
* API Gateway
* Authentication Service

Together, these services provide a scalable and resilient distributed architecture for product management, inventory tracking, order processing, payment authorization, customer notifications, and secure API access.
