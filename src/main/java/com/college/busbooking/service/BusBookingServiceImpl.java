package com.college.busbooking.service;

import com.college.busbooking.dto.BusBookingDTO;
import com.college.busbooking.entity.BusBooking;
import com.college.busbooking.exception.BookingNotFoundException;
import com.college.busbooking.exception.DuplicateSeatException;
import com.college.busbooking.exception.InvalidBookingException;
import com.college.busbooking.mapper.BusBookingMapper;
import com.college.busbooking.repository.BusRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class BusBookingServiceImpl implements BusBookingService {

    private static final int MIN_SEAT = 1;
    private static final int MAX_SEAT = 50;

    private final BusRepository repository;
    private final BusBookingMapper mapper;

    public BusBookingServiceImpl(BusRepository repository, BusBookingMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public BusBookingDTO addBooking(BusBookingDTO dto) {
        BusBooking booking = validateAndNormalize(dto);
        booking.setBookingId(null);
        if (repository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumber(
                booking.getBusNumber(), booking.getTravelDate(), booking.getSeatNumber())) {
            throw duplicate(booking);
        }
        return saveSafely(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> getAllBookings() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public BusBookingDTO getBookingById(Integer id) {
        return mapper.toDto(findOrThrow(id));
    }

    @Override
    @Transactional
    public BusBookingDTO updateBooking(Integer id, BusBookingDTO dto) {
        BusBooking existing = findOrThrow(id);
        BusBooking updated = validateAndNormalize(dto);
        // The booking being edited is excluded, so keeping its own seat is allowed.
        if (repository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumberAndBookingIdNot(
                updated.getBusNumber(), updated.getTravelDate(), updated.getSeatNumber(), id)) {
            throw duplicate(updated);
        }
        existing.setPassengerName(updated.getPassengerName());
        existing.setBusNumber(updated.getBusNumber());
        existing.setSource(updated.getSource());
        existing.setDestination(updated.getDestination());
        existing.setTravelDate(updated.getTravelDate());
        existing.setSeatNumber(updated.getSeatNumber());
        existing.setTicketFare(updated.getTicketFare());
        return saveSafely(existing);
    }

    @Override
    @Transactional
    public void cancelBooking(Integer id) {
        repository.delete(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> searchByRoute(String source, String destination) {
        if (isBlank(source) || isBlank(destination)) {
            throw new InvalidBookingException("Both source and destination are required for route search");
        }
        return mapper.toDtoList(
                repository.findBySourceIgnoreCaseAndDestinationIgnoreCase(source.trim(), destination.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> searchByTravelDate(LocalDate travelDate) {
        if (travelDate == null) {
            throw new InvalidBookingException("Travel date is required");
        }
        return mapper.toDtoList(repository.findByTravelDate(travelDate));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> searchByPassengerName(String passengerName) {
        if (isBlank(passengerName)) {
            throw new InvalidBookingException("Passenger name is required for search");
        }
        return mapper.toDtoList(repository.findByPassengerNameIgnoreCase(passengerName.trim()));
    }

    // ---------------- helpers ----------------

    private BusBooking findOrThrow(Integer id) {
        if (id == null) throw new InvalidBookingException("Booking ID is required");
        return repository.findById(id).orElseThrow(() -> new BookingNotFoundException(id));
    }

    private BusBookingDTO saveSafely(BusBooking booking) {
        try {
            // saveAndFlush forces the INSERT/UPDATE now, so a concurrent duplicate is caught here.
            return mapper.toDto(repository.saveAndFlush(booking));
        } catch (DataIntegrityViolationException ex) {
            throw duplicate(booking);
        }
    }

    private DuplicateSeatException duplicate(BusBooking b) {
        return new DuplicateSeatException("Seat " + b.getSeatNumber() + " on bus " + b.getBusNumber()
                + " is already booked for " + b.getTravelDate());
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** Applies all business rules, trims text and returns a clean entity. */
    private BusBooking validateAndNormalize(BusBookingDTO dto) {
        if (dto == null) throw new InvalidBookingException("Booking data is required");
        if (isBlank(dto.getPassengerName())) throw new InvalidBookingException("Passenger name cannot be empty");
        if (isBlank(dto.getBusNumber())) throw new InvalidBookingException("Bus number cannot be empty");
        if (isBlank(dto.getSource())) throw new InvalidBookingException("Source cannot be empty");
        if (isBlank(dto.getDestination())) throw new InvalidBookingException("Destination cannot be empty");

        String source = dto.getSource().trim();
        String destination = dto.getDestination().trim();
        if (source.equalsIgnoreCase(destination)) {
            throw new InvalidBookingException("Source and destination must not be the same");
        }
        if (dto.getSeatNumber() == null || dto.getSeatNumber() < MIN_SEAT || dto.getSeatNumber() > MAX_SEAT) {
            throw new InvalidBookingException("Seat number must be between " + MIN_SEAT + " and " + MAX_SEAT);
        }
        if (dto.getTravelDate() == null) throw new InvalidBookingException("Travel date is required");
        if (dto.getTravelDate().isBefore(LocalDate.now())) {
            throw new InvalidBookingException("Travel date must be today or a future date");
        }
        if (dto.getTicketFare() == null || dto.getTicketFare().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidBookingException("Ticket fare must be greater than zero");
        }

        BusBooking b = new BusBooking();
        b.setPassengerName(dto.getPassengerName().trim());
        b.setBusNumber(dto.getBusNumber().trim().toUpperCase());
        b.setSource(source);
        b.setDestination(destination);
        b.setTravelDate(dto.getTravelDate());
        b.setSeatNumber(dto.getSeatNumber());
        b.setTicketFare(dto.getTicketFare().setScale(2, RoundingMode.HALF_UP));
        return b;
    }
}
