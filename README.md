# Event Booking and Management System

A full-stack web application for managing events, venues, and bookings with a modern REST API and responsive frontend.

## 🚀 Features

### Core Features
- **Event Management**: Create, update, delete, and view events
- **Venue Management**: Manage different venues with capacity and amenities
- **Booking System**: Users can book events with seat selection
- **User Management**: Registration, authentication, and role-based access
- **Payment Integration**: Simulated payment processing
- **Search & Filter**: Advanced search with multiple criteria

### Technical Features
- **RESTful API**: Complete CRUD operations with proper HTTP methods
- **JWT Authentication**: Secure token-based authentication
- **Data Validation**: Comprehensive input validation and error handling
- **Pagination**: Efficient data loading with pagination support
- **API Documentation**: Swagger/OpenAPI documentation
- **Database Design**: Optimized MySQL schema with relationships
- **Frontend**: Responsive HTML/CSS/JavaScript interface

## 🛠 Tech Stack

### Backend
- **Spring Boot 3.x**: Core framework
- **Spring Data JPA**: Database operations
- **Hibernate**: ORM framework
- **Spring Security**: Authentication and authorization
- **JWT**: Token-based authentication
- **Validation**: Bean validation with custom validators
- **Swagger**: API documentation

### Database
- **MySQL 8.0**: Primary database
- **Flyway**: Database migration

### Frontend
- **HTML5/CSS3**: Structure and styling
- **JavaScript (ES6+)**: Dynamic functionality
- **Bootstrap 5**: Responsive design
- **Axios**: HTTP client for API calls

### Tools
- **Maven**: Build tool
- **Git**: Version control
- **Postman**: API testing

## 📋 Project Structure

```
src/
├── main/
│   ├── java/com/eventbooking/
│   │   ├── controller/     # REST controllers
│   │   ├── service/        # Business logic
│   │   ├── repository/     # Data access layer
│   │   ├── model/          # Entity classes
│   │   ├── dto/            # Data transfer objects
│   │   ├── config/         # Configuration classes
│   │   ├── security/       # Security configuration
│   │   └── exception/      # Custom exceptions
│   ├── resources/
│   │   ├── static/         # Frontend files
│   │   ├── templates/      # HTML templates
│   │   └── db/migration/   # Database migrations
│   └── webapp/             # Web resources
└── test/                   # Unit and integration tests
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- MySQL 8.0
- Maven 3.6+

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Event-Booking-and-Management-Project
   ```

2. **Database Setup**
   ```sql
   CREATE DATABASE event_booking_db;
   CREATE USER 'event_user'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON event_booking_db.* TO 'event_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Configure Application**
   - Update `application.properties` with your database credentials
   - Set JWT secret key

4. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the Application**
   - Frontend: http://localhost:8080
   - API Documentation: http://localhost:8080/swagger-ui.html
   - API Base URL: http://localhost:8080/api/v1

## 📚 API Endpoints

### Authentication
- `POST /api/v1/auth/register` - User registration
- `POST /api/v1/auth/login` - User login
- `POST /api/v1/auth/refresh` - Refresh JWT token

### Events
- `GET /api/v1/events` - Get all events (with pagination)
- `GET /api/v1/events/{id}` - Get event by ID
- `POST /api/v1/events` - Create new event
- `PUT /api/v1/events/{id}` - Update event
- `DELETE /api/v1/events/{id}` - Delete event
- `GET /api/v1/events/search` - Search events

### Venues
- `GET /api/v1/venues` - Get all venues
- `GET /api/v1/venues/{id}` - Get venue by ID
- `POST /api/v1/venues` - Create new venue
- `PUT /api/v1/venues/{id}` - Update venue
- `DELETE /api/v1/venues/{id}` - Delete venue

### Bookings
- `GET /api/v1/bookings` - Get user bookings
- `GET /api/v1/bookings/{id}` - Get booking by ID
- `POST /api/v1/bookings` - Create new booking
- `PUT /api/v1/bookings/{id}` - Update booking
- `DELETE /api/v1/bookings/{id}` - Cancel booking

## 🎯 Key Learning Outcomes

This project demonstrates:

1. **Spring Boot Best Practices**
   - Proper project structure
   - Dependency injection
   - Configuration management
   - Exception handling

2. **Database Design**
   - Entity relationships
   - Data normalization
   - Indexing strategies
   - Migration management

3. **API Design**
   - RESTful principles
   - HTTP status codes
   - Request/response patterns
   - API documentation

4. **Security**
   - JWT implementation
   - Password encryption
   - Role-based access control
   - Input validation

5. **Frontend Integration**
   - AJAX calls
   - DOM manipulation
   - Form handling
   - Responsive design

## 🔧 Customization Ideas

To make your portfolio stand out, consider adding:

- **Real-time features**: WebSocket for live booking updates
- **Email notifications**: Send confirmation emails
- **File upload**: Event images and documents
- **Analytics**: Booking statistics and reports
- **Mobile app**: React Native or Flutter
- **Payment gateway**: Stripe or PayPal integration
- **Social features**: User reviews and ratings
- **Calendar integration**: Google Calendar API

## 📝 Testing

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify

# Generate test coverage report
mvn jacoco:report
```

## 🚀 Deployment

### Local Development
```bash
mvn spring-boot:run
```

### Production Build
```bash
mvn clean package
java -jar target/event-booking-0.0.1-SNAPSHOT.jar
```

## 📄 License

This project is for educational purposes and portfolio demonstration.

## 🤝 Contributing

This is a portfolio project, but feel free to fork and enhance it for your own learning!

---

**Note**: This project is designed to showcase your Java backend development skills to potential employers. Make sure to customize it according to your specific needs and add your own unique features to make it stand out!
