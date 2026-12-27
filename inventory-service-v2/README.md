# Inventory Service

The Inventory Service is a Spring Boot microservice responsible for managing product inventory and ensuring that customer orders can be fulfilled without overselling stock.

The service validates inventory availability, creates temporary inventory reservations during the order process, and coordinates inventory consumption after successful payment authorization. It is designed to support high-concurrency environments while maintaining inventory consistency and preventing race conditions.

The service listens on **port 8082** and persists inventory data in **MySQL**, which runs as a Docker container on **port 3316**.

## Responsibilities

The Inventory Service is responsible for:

* Validating product availability
* Creating temporary inventory reservations
* Preventing overselling of products
* Managing inventory allocation during order processing
* Releasing expired reservations
* Consuming reserved inventory after successful payment
* Maintaining inventory consistency in concurrent environments

## Inventory Reservation Strategy

To prevent overselling, the service implements a **Soft Reservation Pattern**.

When an order is submitted:

1. The service verifies that sufficient inventory exists.
2. A reservation record is created for each order item.
3. The requested quantity is added to the **reserved inventory** count.
4. The reservation status is set to **RESERVED**.

This approach temporarily allocates inventory while payment processing is completed, preventing other customers from purchasing the same stock.

### Reservation Lifecycle

#### RESERVED

Inventory has been successfully allocated for an order and is awaiting payment confirmation.

#### CONSUMED

Payment has been successfully authorized. The reservation is finalized and inventory is permanently deducted from available stock.

Actions performed:

* Available inventory is decremented
* Reserved inventory is reduced
* Reservation status is updated to **CONSUMED**

#### EXPIRED

Payment was not completed within the reservation window or the order was abandoned.

Actions performed:

* Reserved inventory is released
* Available inventory remains unchanged
* Reservation status is updated to **EXPIRED**

## Concurrency Control

To ensure inventory consistency under heavy load, the service uses **Pessimistic Locking** during inventory reservation operations.

This prevents:

* Overselling inventory
* Lost updates
* Race conditions between concurrent orders
* Inventory inconsistencies caused by simultaneous reservation requests

By acquiring database-level locks during stock validation and reservation creation, only one transaction can modify inventory records at a time.

## Reservation Expiration Processing

Inventory reservations remain in the **RESERVED** state for **5 minutes**, providing sufficient time for payment authorization to complete.

If payment is not completed within the reservation window, the reservation is automatically expired and inventory is released back into the available stock pool.

### Background Worker

A scheduled background process continuously scans for expired reservations and performs the necessary inventory adjustments.

Responsibilities include:

* Identifying expired reservations
* Releasing reserved inventory
* Updating reservation statuses
* Maintaining inventory accuracy

## Distributed Scheduling with ShedLock

The service uses **ShedLock** to coordinate scheduled tasks across multiple application instances.

ShedLock ensures that only a single scheduler instance processes expired reservations at any given time, preventing:

* Duplicate processing
* Concurrent reservation updates
* Inventory inconsistencies
* Distributed race conditions

This approach allows the service to scale horizontally while maintaining safe execution of scheduled jobs.

## Technology Stack

* Java
* Spring Boot
* Spring Data JPA
* MySQL
* Docker
* Maven
* ShedLock
* OpenFeign
* Hibernate Pessimistic Locking

## Database

The Inventory Service uses MySQL to store:

* Product inventory levels
* Reserved inventory counts
* Inventory reservation records
* Reservation statuses
* Reservation timestamps

## Service Configuration

| Component         | Port |
| ----------------- | ---- |
| Inventory Service | 8082 |
| MySQL             | 3316 |

## Inventory Processing Flow

### Order Placement

1. Order Service submits an inventory validation request.
2. Inventory Service verifies stock availability.
3. Pessimistic locks are acquired on affected inventory records.
4. Reservation records are created.
5. Requested quantities are added to reserved inventory.
6. Reservation status is set to **RESERVED**.

### Successful Payment

1. Payment authorization succeeds.
2. Reservation status is updated to **CONSUMED**.
3. Available inventory is decremented.
4. Reserved inventory is reduced accordingly.

### Failed or Abandoned Payment

1. Reservation remains in **RESERVED** status.
2. After 5 minutes, the background worker detects expiration.
3. Reservation status is updated to **EXPIRED**.
4. Reserved inventory is released back into available stock.

## Microservice Ecosystem

This service is part of a larger e-commerce platform composed of multiple backend microservices:

* Product Service
* Order Service
* Payment Service
* Notification Service
* API Gateway
* Authentication Service

Together, these services provide a scalable and resilient distributed architecture for product management, inventory tracking, order processing, payment authorization, customer notifications, and secure API access.
