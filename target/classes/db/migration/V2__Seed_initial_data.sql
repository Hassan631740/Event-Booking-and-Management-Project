-- Seed initial data for Event Booking System
-- This migration adds sample data for testing and demonstration

-- Insert sample users (password is 'password123' encoded with BCrypt)
INSERT INTO users (username, email, password, first_name, last_name, phone_number, role) VALUES
('admin', 'admin@eventbooking.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Admin', 'User', '+1234567890', 'ADMIN'),
('organizer1', 'organizer1@eventbooking.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'John', 'Organizer', '+1234567891', 'ORGANIZER'),
('organizer2', 'organizer2@eventbooking.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Jane', 'EventManager', '+1234567892', 'ORGANIZER'),
('user1', 'user1@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Alice', 'Johnson', '+1234567893', 'USER'),
('user2', 'user2@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Bob', 'Smith', '+1234567894', 'USER'),
('user3', 'user3@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Carol', 'Davis', '+1234567895', 'USER');

-- Insert sample venues
INSERT INTO venues (name, address, city, state, zip_code, country, capacity, description, amenities, image_url) VALUES
('Grand Conference Center', '123 Main Street', 'New York', 'NY', '10001', 'USA', 500, 'A modern conference center in the heart of Manhattan', 'WiFi, Projector, Sound System, Catering', 'https://example.com/venue1.jpg'),
('Community Hall', '456 Oak Avenue', 'Los Angeles', 'CA', '90210', 'USA', 200, 'Intimate community hall perfect for local events', 'WiFi, Kitchen, Parking', 'https://example.com/venue2.jpg'),
('Tech Innovation Hub', '789 Innovation Drive', 'San Francisco', 'CA', '94105', 'USA', 300, 'State-of-the-art facility for tech events and conferences', 'WiFi, AV Equipment, Coffee Bar, Meeting Rooms', 'https://example.com/venue3.jpg'),
('Riverside Convention Center', '321 River Road', 'Chicago', 'IL', '60601', 'USA', 1000, 'Large convention center with river views', 'WiFi, Multiple Halls, Catering, Parking', 'https://example.com/venue4.jpg'),
('Downtown Theater', '654 Theater Street', 'Boston', 'MA', '02101', 'USA', 150, 'Historic theater with modern amenities', 'WiFi, Sound System, Lighting, Bar', 'https://example.com/venue5.jpg');

-- Insert sample events
INSERT INTO events (title, description, event_date, duration_minutes, price, capacity, available_seats, category, venue_id, organizer_id) VALUES
('Tech Conference 2024', 'Annual technology conference featuring the latest innovations in software development, AI, and cloud computing.', '2024-06-15 09:00:00', 480, 299.99, 500, 450, 'Technology', 1, 2),
('Startup Networking Event', 'Connect with fellow entrepreneurs and investors in an intimate networking setting.', '2024-05-20 18:00:00', 180, 49.99, 200, 180, 'Networking', 2, 3),
('AI Workshop Series', 'Hands-on workshop covering machine learning fundamentals and practical applications.', '2024-07-10 10:00:00', 240, 199.99, 300, 250, 'Education', 3, 2),
('Annual Business Summit', 'Comprehensive business conference covering strategy, leadership, and market trends.', '2024-08-25 08:00:00', 600, 399.99, 1000, 800, 'Business', 4, 3),
('Jazz Night', 'An evening of live jazz music featuring local and international artists.', '2024-06-08 19:00:00', 180, 79.99, 150, 120, 'Entertainment', 5, 2),
('Web Development Bootcamp', 'Intensive 2-day bootcamp covering modern web development technologies.', '2024-07-22 09:00:00', 960, 299.99, 200, 150, 'Education', 2, 3),
('Marketing Masterclass', 'Learn advanced marketing strategies from industry experts.', '2024-09-12 09:00:00', 300, 149.99, 300, 280, 'Business', 3, 2),
('Community Art Exhibition', 'Local artists showcase their work in a community-driven exhibition.', '2024-06-30 14:00:00', 240, 25.00, 200, 180, 'Arts', 2, 3);

-- Insert sample bookings
INSERT INTO bookings (number_of_seats, total_amount, seat_numbers, status, payment_status, user_id, event_id) VALUES
(2, 599.98, 'A1,A2', 'CONFIRMED', 'PAID', 4, 1),
(1, 49.99, 'B5', 'CONFIRMED', 'PAID', 5, 2),
(3, 599.97, 'C1,C2,C3', 'CONFIRMED', 'PAID', 6, 3),
(1, 399.99, 'D10', 'PENDING', 'PENDING', 4, 4),
(2, 159.98, 'E7,E8', 'CONFIRMED', 'PAID', 5, 5),
(1, 299.99, 'F3', 'CONFIRMED', 'PAID', 6, 6);
