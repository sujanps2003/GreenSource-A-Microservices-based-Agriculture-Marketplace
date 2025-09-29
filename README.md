# 🌱 GreenSource - Microservices-based Agriculture Marketplace

A microservices-based application built with **Spring Boot, Eureka Server, API Gateway, and JWT Authentication**.  
It enables **Farmers** to list products, **Consumers** to place orders, and supports secure **Payment processing**.


## 📌 Features
- **User Service** → User registration, login, JWT token generation (Farmer & Consumer roles).  
- **Product Service** → Farmers add/manage products; consumers browse products; stock managed during orders.  
- **Order Service** → Consumers create/cancel/update orders; communicates with Product & Payment services.  
- **Payment Service** → Mock payment service for order payments.  
- **Eureka Server** → Service registry for discovery.  
- **API Gateway** → Single entry point; routes requests; validates tokens.  

## 🏗️ Architecture
![Architecture Diagram](images/images_diagram1.png)

## 📦 Dependencies (Key from each pom.xml)
### ✅ Common Across Services
- spring-boot-starter-web → REST APIs
- spring-boot-starter-data-jpa → ORM (Hibernate)
- spring-boot-starter-security → Security base
- spring-boot-starter-validation → Input validation
- mysql-connector-j → MySQL DB
- lombok → Boilerplate code reduction
- spring-cloud-starter-netflix-eureka-client → Service discovery
- io.jsonwebtoken:jjwt-* → JWT creation & validation

## 📌 Service-Specific
### API Gateway:
- spring-cloud-starter-gateway
- spring-cloud-starter-circuitbreaker-reactor-resilience4j
- spring-boot-starter-webflux

### Eureka Server:
- spring-cloud-starter-netflix-eureka-server

### Order Service & Payment Service:
- spring-cloud-starter-openfeign (service-to-service calls)
- spring-boot-starter-actuator (monitoring/health checks)

## ⚙️ Tech Stack
- Java 21 
- Spring Boot 3.3.4  
- Spring Cloud (Eureka, Gateway, Feign Clients)  
- Spring Security + JWT  
- Spring Data JPA + MySQL  
- Maven  

## 🚀 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/sujanps2003/GreenSource-A-Microservices-based-Agriculture-Marketplace.git
cd GreenSource-A-Microservices-based-Agriculture-Marketplace
```
### 2. Configure MySQL Database
Each service requires its own database:
- greensource_userdb
- greensource_productdb
- greensource_orderdb
- greensource_paymentdb

Update credentials inside each service’s application.yml.

### 3. Run Services
Start in this order:

1. Start Eureka Server
```bash
cd eureka-server
mvn spring-boot:run
```

2. Start API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```

3. Start User Service
```bash
cd greensource_userservice_2417381
mvn spring-boot:run
```
4. Start Product Service
```bash
cd greensource_productservice_2416812
mvn spring-boot:run
```
5. Start Order Service
```bash
cd greensource_orderservice_2416131
mvn spring-boot:run
```
6. Start Payment Service
```bash
cd greensource_paymentservice_2416116
mvn spring-boot:run
```
