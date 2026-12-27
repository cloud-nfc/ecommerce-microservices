# Authentication Service

The Authentication Service is a Spring Boot microservice responsible for user authentication and authorization within the e-commerce platform.

It serves as the platform's centralized identity provider, validating user credentials and issuing JWT (JSON Web Token) access tokens that are used to securely access protected resources across the microservice ecosystem.

The service authenticates users against credentials stored in a MySQL database and leverages industry-standard password hashing techniques to ensure secure credential storage.

The Authentication Service listens on **port 9002** and uses a **MySQL** database running in a Docker container on **port 3346**.

## Responsibilities

The Authentication Service is responsible for:

* User authentication
* User authorization
* Credential validation
* Secure password storage
* JWT token generation
* Identity verification
* Access token issuance

## Authentication Workflow

When a user attempts to sign in:

1. The user submits a username and password.
2. The Authentication Service retrieves the user's credentials from the database.
3. The submitted password is validated using BCrypt.
4. If authentication succeeds, a JWT token is generated.
5. The JWT token is returned to the client.
6. The client includes the token in subsequent requests to protected APIs.

## Password Security

User passwords are never stored in plain text.

The service uses **BCrypt**, a widely adopted password hashing algorithm designed specifically for secure password storage.

### Password Hashing Process

When a user password is stored:

1. BCrypt generates a unique salt.
2. The password and salt are combined.
3. A secure hash is generated.
4. Only the resulting hash is stored in the database.

### Password Verification

During authentication:

1. The stored BCrypt hash is retrieved.
2. BCrypt extracts the embedded salt from the stored hash.
3. The submitted password is hashed using the same salt.
4. The newly generated hash is compared to the stored hash.
5. Authentication succeeds only if both hashes match.

### Benefits of BCrypt

* Salted password hashing
* Protection against rainbow table attacks
* Adaptive work factor for increased security
* Industry-standard password protection

## JWT Authentication

Upon successful authentication, the service issues a **JSON Web Token (JWT)**.

The JWT serves as proof of authentication and allows clients to access protected resources without repeatedly transmitting credentials.

### JWT Usage

1. User authenticates once.
2. JWT token is issued.
3. Client stores the token.
4. Token is included in the Authorization header for future requests.
5. API Gateway validates the token before forwarding requests to downstream services.

### Benefits

* Stateless authentication
* Reduced authentication overhead
* Improved scalability
* Secure access control across microservices

## Authorization

The Authentication Service is responsible for establishing user identity and issuing trusted access tokens.

Authorization decisions throughout the platform can then be enforced based on the claims contained within the JWT token.

Examples include:

* Role-based access control
* Endpoint protection
* Service-level authorization policies

## Technology Stack

* Java
* Spring Boot
* Spring Security
* JWT
* BCrypt
* MySQL
* Docker
* Maven

## Database

The Authentication Service uses MySQL to store:

* User accounts
* Usernames
* BCrypt password hashes
* User roles and permissions
* Authentication metadata

## Service Configuration

| Component              | Port |
| ---------------------- | ---- |
| Authentication Service | 9002 |
| MySQL                  | 3346 |

## Authentication Flow

1. User submits credentials.
2. Authentication Service retrieves user record.
3. BCrypt validates the password.
4. User identity is verified.
5. JWT token is generated.
6. Token is returned to the client.
7. Client uses the token to access protected services.

## Security Considerations

The Authentication Service incorporates several security best practices:

* Password hashing with BCrypt
* Salted password storage
* Stateless JWT authentication
* Centralized identity management
* Secure credential validation
* Separation of authentication and business logic

By centralizing authentication and authorization concerns, the platform provides a consistent and secure security model across all microservices.

## Microservice Ecosystem

The Authentication Service provides authentication and authorization capabilities for the following services:

* Product Service
* Order Service
* Inventory Service
* Payment Service
* Notification Service
* API Gateway

Together, these services form a secure, scalable, and resilient e-commerce platform built using a microservices architecture.
