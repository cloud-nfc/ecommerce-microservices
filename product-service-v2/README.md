# Product Service

The Product Service is a Spring Boot microservice responsible for managing product information for an e-commerce platform. It provides APIs for creating and retrieving products.

The service runs on **port 8080** and persists product data in **MongoDB**, a NoSQL document database. MongoDB is deployed as a Docker container and listens on **port 27017**.

## Technology Stack

* Java
* Spring Boot
* Spring Data MongoDB
* MongoDB
* Docker
* Maven

## Database

The Product Service uses MongoDB to store product information, including details such as product names, descriptions, pricing, and inventory-related metadata. MongoDB's document-oriented architecture provides flexibility and scalability for managing product catalog data.

## Service Configuration

| Component       | Port  |
| --------------- | ----- |
| Product Service | 8080  |
| MongoDB         | 27017 |

## Microservice Ecosystem

This service is part of a larger e-commerce platform composed of multiple backend microservices:

* Order Service
* Inventory Service
* Payment Service
* Notification Service
* API Gateway
* Authentication Service

Together, these services provide a scalable, distributed architecture for managing product catalogs, order processing, inventory management, payment processing, user authentication, and customer notifications.
