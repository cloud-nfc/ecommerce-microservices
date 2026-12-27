# Order Service

The Order Service is a Spring Boot microservice responsible for managing customer orders within an e-commerce platform. It serves as the central orchestration component for the order processing workflow, coordinating interactions between multiple downstream services to ensure successful order fulfillment.

The service listens on **port 8081** and persists order data in **MySQL**, which runs as a Docker container on **port 3306**.

## Responsibilities

The Order Service is responsible for:

* Creating and managing customer orders
* Coordinating inventory validation
* Initiating payment processing
* Persisting order information
* Publishing order-related events for downstream services
* Managing order lifecycle states

## Architecture

This service implements the **Orchestrator Pattern**, acting as the central coordinator for the order processing workflow.

### Synchronous Communication

The Order Service communicates synchronously with:

* **Inventory Service** – Verifies product availability before an order is processed.
* **Payment Service** – Processes and authorizes customer payments.

### Asynchronous Communication

The Order Service communicates asynchronously with:

* **Notification Service** – Sends order confirmations and customer notifications after order processing events occur.

This hybrid communication model combines the simplicity of synchronous service orchestration with the scalability and decoupling benefits of event-driven messaging.

## Resiliency

To improve reliability, the Order Service implements the **Retry Pattern** when communicating with the Payment Service.

In cases where payment processing fails due to transient or intermittent issues, the service automatically retries the payment request before marking the transaction as failed. This approach helps mitigate temporary network disruptions and service availability issues while improving overall system resilience.

## Technology Stack

* Java
* Spring Boot
* Spring Data JPA
* MySQL
* Docker
* Maven
* OpenFeign (Service-to-Service Communication)
* Kafka (Event-Driven Messaging)

## Database

The Order Service uses MySQL to store order information, including:

* Order details
* Customer information
* Order status
* Payment status
* Order timestamps

## Service Configuration

| Component     | Port |
| ------------- | ---- |
| Order Service | 8081 |
| MySQL         | 3306 |

## Order Processing Flow

1. Customer submits an order.
2. Order Service validates inventory through the Inventory Service.
3. If inventory is available, Order Service initiates payment processing through the Payment Service.
4. If payment processing encounters a transient failure, retry logic is applied.
5. Upon successful payment authorization, the order is persisted.
6. An event is published for downstream consumers.
7. Notification Service consumes the event and sends customer notifications.

## Microservice Ecosystem

This service is part of a larger e-commerce platform composed of multiple backend microservices:

* Product Service
* Inventory Service
* Payment Service
* Notification Service
* API Gateway
* Authentication Service

Together, these services provide a scalable and resilient distributed architecture for product management, inventory tracking, order processing, payment authorization, customer notifications, and secure API access.
