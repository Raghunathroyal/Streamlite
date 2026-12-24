# StreamLite

A Java Spring Boot subscription management application with Razorpay Test Mode payment integration.

## Technologies Used
- Java 21
- Spring Boot
- Spring Data JPA
- MySQL
- HTML, CSS, JavaScript
- Maven
- Razorpay Test Mode
- Postman

## Features
- User registration and login
- Password encryption using BCrypt
- Subscription plans: Basic, Standard, Premium
- Razorpay test payment integration
- Payment signature verification
- Duplicate payment protection
- Subscription activation after successful payment
- User subscription dashboard

## Subscription Plans

| Plan | Price | Duration |
|---|---:|---|
| Basic | ₹199 | 30 Days |
| Standard | ₹399 | 30 Days |
| Premium | ₹599 | 30 Days |

## How to Run
1. Clone the repository.
2. Open the project in Eclipse.
3. Configure MySQL database.
4. Set Razorpay test credentials as environment variables.
5. Run the Spring Boot application.
6. Open `http://localhost:8083/login.html`.

## Author
Raghunathroyal
