package com.college.busbooking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Maps to the BusBookings table (Layer 3 entity / Layer 4 table). */
@Entity
@Table(name = "BusBookings",
        uniqueConstraints = @UniqueConstraint(name = "uk_bus_date_seat",
                columnNames = {"BusNumber", "TravelDate", "SeatNumber"}),
        indexes = {
                @Index(name = "idx_source_dest", columnList = "Source,Destination"),
                @Index(name = "idx_travel_date", columnList = "TravelDate"),
                @Index(name = "idx_passenger", columnList = "PassengerName")
        })
public class BusBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingID")
    private Integer bookingId;

    @Column(name = "PassengerName", nullable = false, length = 100)
    private String passengerName;

    @Column(name = "BusNumber", nullable = false, length = 20)
    private String busNumber;

    @Column(name = "Source", nullable = false, length = 50)
    private String source;

    @Column(name = "Destination", nullable = false, length = 50)
    private String destination;

    @Column(name = "TravelDate", nullable = false)
    private LocalDate travelDate;

    @Column(name = "SeatNumber", nullable = false)
    private Integer seatNumber;

    @Column(name = "TicketFare", nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketFare;

    public BusBooking() { }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public LocalDate getTravelDate() { return travelDate; }
    public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }
    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }
    public BigDecimal getTicketFare() { return ticketFare; }
    public void setTicketFare(BigDecimal ticketFare) { this.ticketFare = ticketFare; }
}
