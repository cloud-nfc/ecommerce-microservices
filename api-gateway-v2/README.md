# API Gateway

The API Gateway serves as the single entry point into the e-commerce platform's microservice ecosystem.

It centralizes common cross-cutting concerns such as authentication, request routing, load balancing, resiliency, and logging, allowing backend services to focus exclusively on business logic.

All client requests are routed through the API Gateway before reaching downstream services. The gateway validates authentication tokens, applies routing rules, and forwards requests to the appropriate microservice instance.

The API Gateway listens on **port 8765**.

## Responsibilities

The API Gateway is responsible for:

* Centralized request routing
* Authentication and authorization
* JWT token validation
* Load balancing across service instances
* Circuit breaker protection
* Centralized logging
* Request forwarding
* Service abstraction for clients

## Architecture

The API Gateway acts as the front door to the microservices platform.

Instead of clients communicating directly with backend services, all requests pass through the gateway, providing a unified and secure access layer.

### Benefits

* Simplified client integration
* Centralized security enforcement
* Improved observability
* Reduced client complexity
* Consistent routing policies
* Enhanced resiliency

## Authentication and Security

The platform uses **JWT (JSON Web Token)** based authentication.

### Sign-In Endpoint

The only publicly accessible endpoint is:

```text
/signin
```

This endpoint authenticates users and returns a JWT token.

### Protected Endpoints

All other API endpoints require a valid JWT token.

For each incoming request, the gateway:

1. Extracts the JWT token from the Authorization header.
2. Validates the token.
3. Verifies authentication and authorization requirements.
4. Routes the request to the appropriate downstream service.

Requests containing invalid, expired, or missing tokens are rejected before reaching backend services.

## Request Routing

The API Gateway defines custom routes for all backend microservices.

Incoming requests are mapped to their corresponding service endpoints and forwarded transparently to the appropriate destination.

Example routing responsibilities include:

* Product Service requests
* Order Service requests
* Inventory Service requests
* Payment Service requests
* Notification Service requests
* Authentication Service requests

This abstraction allows backend services to evolve independently without impacting client integrations.

## Load Balancing

The gateway incorporates load balancing to distribute traffic across available service instances.

When multiple instances of a service are running, requests are automatically routed to an appropriate instance, improving:

* Scalability
* Availability
* Fault tolerance
* Resource utilization

This enables horizontal scaling of backend services without requiring changes to client applications.

## Circuit Breaker Pattern

To improve resiliency, the API Gateway supports the **Circuit Breaker Pattern**.

Circuit breakers help prevent cascading failures when downstream services become unavailable or experience performance degradation.

Benefits include:

* Faster failure detection
* Reduced resource exhaustion
* Improved system stability
* Graceful degradation during outages

## Centralized Logging

The API Gateway provides a centralized location for request and response logging.

Common logging capabilities include:

* Incoming request tracking
* Route monitoring
* Authentication events
* Error logging
* Performance metrics

Centralizing these concerns simplifies troubleshooting and operational monitoring across the platform.

## Technology Stack

* Java
* Spring Boot
* Spring Cloud Gateway
* Spring Security
* JWT Authentication
* Load Balancer
* Maven

## Service Configuration

| Component   | Port |
| ----------- | ---- |
| API Gateway | 8765 |

## Request Flow

1. Client sends a request to the API Gateway.
2. Gateway validates the JWT token.
3. Security checks are performed.
4. Routing rules determine the target service.
5. Load balancer selects an appropriate service instance.
6. Request is forwarded to the destination service.
7. Response is returned through the gateway to the client.

## Cross-Cutting Concerns

The API Gateway centralizes several platform-wide concerns:

* Authentication
* Authorization
* Routing
* Load balancing
* Logging
* Resiliency
* Traffic management

By centralizing these responsibilities, downstream services remain lightweight, focused, and easier to maintain.

## Microservice Ecosystem

The API Gateway provides access to the following backend services:

* Product Service
* Order Service
* Inventory Service
* Payment Service
* Notification Service
* Authentication Service

Together, these services provide a scalable and resilient distributed architecture for product management, inventory tracking, order processing, payment authorization, customer notifications, and secure API access.
