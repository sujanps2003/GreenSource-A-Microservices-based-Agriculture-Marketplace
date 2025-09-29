# Payment Service

This is the Payment microservice for the GreenSource application, responsible for handling payment processing and management.

## Features

- Process payments for orders
- Support multiple payment methods (Credit Card, Debit Card, PayPal, Bank Transfer)
- Payment status management (PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED, CANCELLED)
- Payment refund functionality
- Integration with Eureka service discovery

## API Endpoints

### Payment Processing
- `POST /api/payments` - Process a new payment
- `GET /api/payments/{id}` - Get payment by ID
- `GET /api/payments/order/{orderId}` - Get all payments for an order
- `GET /api/payments/status/{status}` - Get payments by status
- `GET /api/payments` - Get all payments

### Payment Management
- `PUT /api/payments/{id}/status` - Update payment status
- `PUT /api/payments/{id}/refund` - Refund a payment

## Database Schema

The payment service uses the following table structure:

```sql
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    transaction_date TIMESTAMP NOT NULL
);
```

## Configuration

- **Port**: 8085
- **Database**: greensource_paymentdb
- **Service Name**: payment-service
- **Eureka Registration**: http://localhost:8761/eureka/

## Payment Methods Supported

- CREDIT_CARD
- DEBIT_CARD
- PAYPAL
- BANK_TRANSFER

## Payment Status Flow

1. **PENDING** → PROCESSING, CANCELLED
2. **PROCESSING** → COMPLETED, FAILED, CANCELLED
3. **COMPLETED** → REFUNDED
4. **FAILED, REFUNDED, CANCELLED** → No further transitions allowed

## Running the Service

1. Ensure MySQL is running and create the `greensource_paymentdb` database
2. Run the database script: `src/main/resources/dbscript.sql`
3. Start the Eureka server
4. Run the application: `./mvnw spring-boot:run`

## Integration

This service integrates with:
- **Order Service**: References order_id for payment processing
- **Eureka Server**: For service discovery and registration

