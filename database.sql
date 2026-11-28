-- Bus Travel Booking Management System - database script
CREATE DATABASE IF NOT EXISTS bus_booking_db;
USE bus_booking_db;

CREATE TABLE IF NOT EXISTS BusBookings (
    BookingID     INT           NOT NULL AUTO_INCREMENT,
    PassengerName VARCHAR(100)  NOT NULL,
    BusNumber     VARCHAR(20)   NOT NULL,
    Source        VARCHAR(50)   NOT NULL,
    Destination   VARCHAR(50)   NOT NULL,
    TravelDate    DATE          NOT NULL,
    SeatNumber    INT           NOT NULL,
    TicketFare    DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (BookingID),
    CONSTRAINT uk_bus_date_seat UNIQUE (BusNumber, TravelDate, SeatNumber),
    CONSTRAINT chk_seat_range   CHECK (SeatNumber BETWEEN 1 AND 50),
    CONSTRAINT chk_fare_positive CHECK (TicketFare > 0),
    INDEX idx_source_dest (Source, Destination),
    INDEX idx_travel_date (TravelDate),
    INDEX idx_passenger (PassengerName)
);

-- Optional sample data
INSERT INTO BusBookings (PassengerName, BusNumber, Source, Destination, TravelDate, SeatNumber, TicketFare) VALUES
('Chetan Shetty','KA19-F1234','Mangalore','Bangalore','2026-12-15',12,850.00),
('Anita Rao','KA19-F1234','Mangalore','Bangalore','2026-12-15',13,850.00),
('Rahul Nair','KA20-B5678','Udupi','Mysore','2026-12-20',5,620.50);
