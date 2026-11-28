package com.college.busbooking.controller;

import com.college.busbooking.dto.BusBookingDTO;
import com.college.busbooking.service.BusBookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Layer 1: Presentation layer (REST endpoints). */
@RestController
@RequestMapping({"/api/v1/bus-bookings", "/api/v1/busbookings"})
public class BusBookingController {

    private final BusBookingService service;

    public BusBookingController(BusBookingService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BusBookingDTO> create(@Valid @RequestBody BusBookingDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addBooking(dto));
    }

    @GetMapping
    public ResponseEntity<List<BusBookingDTO>> getAll() {
        return ResponseEntity.ok(service.getAllBookings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusBookingDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getBookingById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BusBookingDTO> update(@PathVariable Integer id, @Valid @RequestBody BusBookingDTO dto) {
        return ResponseEntity.ok(service.updateBooking(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        service.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/route")
    public ResponseEntity<List<BusBookingDTO>> routeReport(@RequestParam String source,
                                                           @RequestParam("dest") String dest) {
        return ResponseEntity.ok(service.searchByRoute(source, dest));
    }

    @GetMapping("/reports/date")
    public ResponseEntity<List<BusBookingDTO>> dateReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate) {
        return ResponseEntity.ok(service.searchByTravelDate(travelDate));
    }

    @GetMapping("/reports/passenger")
    public ResponseEntity<List<BusBookingDTO>> passengerReport(@RequestParam String passengerName) {
        return ResponseEntity.ok(service.searchByPassengerName(passengerName));
    }
}