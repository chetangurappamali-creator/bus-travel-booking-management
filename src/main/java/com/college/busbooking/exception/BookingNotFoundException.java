package com.college.busbooking.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(Integer id) {
        super("Booking not found with ID: " + id);
    }
}
