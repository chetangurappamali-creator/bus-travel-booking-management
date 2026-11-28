package com.college.busbooking.service;

import com.college.busbooking.dto.BusBookingDTO;
import com.college.busbooking.entity.BusBooking;
import com.college.busbooking.exception.BookingNotFoundException;
import com.college.busbooking.exception.DuplicateSeatException;
import com.college.busbooking.exception.InvalidBookingException;
import com.college.busbooking.mapper.BusBookingMapper;
import com.college.busbooking.repository.BusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusBookingServiceImplTest {

    @Mock
    private BusRepository repository;

    private BusBookingServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BusBookingServiceImpl(repository, new BusBookingMapper());
    }

    private BusBookingDTO validDto() {
        BusBookingDTO d = new BusBookingDTO();
        d.setPassengerName("  Chetan  ");
        d.setBusNumber("ka19-f1234");
        d.setSource("Mangalore");
        d.setDestination("Bangalore");
        d.setTravelDate(LocalDate.now().plusDays(5));
        d.setSeatNumber(12);
        d.setTicketFare(new BigDecimal("850"));
        return d;
    }

    private BusBooking entity(int id) {
        BusBooking b = new BusBooking();
        b.setBookingId(id);
        b.setPassengerName("Chetan");
        b.setBusNumber("KA19-F1234");
        b.setSource("Mangalore");
        b.setDestination("Bangalore");
        b.setTravelDate(LocalDate.now().plusDays(5));
        b.setSeatNumber(12);
        b.setTicketFare(new BigDecimal("850.00"));
        return b;
    }

    @Test
    void addBooking_success_trimsInput() {
        when(repository.saveAndFlush(any(BusBooking.class))).thenAnswer(i -> {
            BusBooking b = i.getArgument(0);
            b.setBookingId(1);
            return b;
        });
        BusBookingDTO result = service.addBooking(validDto());
        assertEquals(1, result.getBookingId());
        assertEquals("Chetan", result.getPassengerName());
        assertEquals("KA19-F1234", result.getBusNumber());
        assertEquals(new BigDecimal("850.00"), result.getTicketFare());
    }

    @Test
    void addBooking_sameSourceAndDestination_rejected() {
        BusBookingDTO d = validDto();
        d.setDestination(" MANGALORE ");
        assertThrows(InvalidBookingException.class, () -> service.addBooking(d));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void addBooking_invalidSeat_rejected() {
        BusBookingDTO low = validDto();
        low.setSeatNumber(0);
        BusBookingDTO high = validDto();
        high.setSeatNumber(51);
        assertThrows(InvalidBookingException.class, () -> service.addBooking(low));
        assertThrows(InvalidBookingException.class, () -> service.addBooking(high));
    }

    @Test
    void addBooking_pastDate_rejected() {
        BusBookingDTO d = validDto();
        d.setTravelDate(LocalDate.now().minusDays(1));
        assertThrows(InvalidBookingException.class, () -> service.addBooking(d));
    }

    @Test
    void addBooking_zeroFare_rejected() {
        BusBookingDTO d = validDto();
        d.setTicketFare(BigDecimal.ZERO);
        assertThrows(InvalidBookingException.class, () -> service.addBooking(d));
    }

    @Test
    void addBooking_duplicateSeat_rejected() {
        when(repository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumber(anyString(), any(LocalDate.class), anyInt()))
                .thenReturn(true);
        assertThrows(DuplicateSeatException.class, () -> service.addBooking(validDto()));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void updateBooking_keepingOwnSeat_isAllowed() {
        when(repository.findById(7)).thenReturn(Optional.of(entity(7)));
        when(repository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumberAndBookingIdNot(
                anyString(), any(LocalDate.class), anyInt(), eq(7))).thenReturn(false);
        when(repository.saveAndFlush(any(BusBooking.class))).thenAnswer(i -> i.getArgument(0));
        BusBookingDTO result = service.updateBooking(7, validDto());
        assertEquals(12, result.getSeatNumber());
    }

    @Test
    void updateBooking_seatTakenByAnother_rejected() {
        when(repository.findById(7)).thenReturn(Optional.of(entity(7)));
        when(repository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumberAndBookingIdNot(
                anyString(), any(LocalDate.class), anyInt(), eq(7))).thenReturn(true);
        assertThrows(DuplicateSeatException.class, () -> service.updateBooking(7, validDto()));
    }

    @Test
    void getUpdateDelete_unknownId_throwsNotFound() {
        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(BookingNotFoundException.class, () -> service.getBookingById(99));
        assertThrows(BookingNotFoundException.class, () -> service.updateBooking(99, validDto()));
        assertThrows(BookingNotFoundException.class, () -> service.cancelBooking(99));
    }

    @Test
    void cancelBooking_success() {
        BusBooking b = entity(3);
        when(repository.findById(3)).thenReturn(Optional.of(b));
        service.cancelBooking(3);
        verify(repository).delete(b);
    }

    @Test
    void routeReport_success() {
        when(repository.findBySourceIgnoreCaseAndDestinationIgnoreCase("Mangalore", "Bangalore"))
                .thenReturn(List.of(entity(1)));
        assertEquals(1, service.searchByRoute(" Mangalore ", "Bangalore").size());
    }

    @Test
    void dateReport_success() {
        LocalDate date = LocalDate.now().plusDays(5);
        when(repository.findByTravelDate(date)).thenReturn(List.of(entity(1), entity(2)));
        assertEquals(2, service.searchByTravelDate(date).size());
    }

    @Test
    void passengerReport_success() {
        when(repository.findByPassengerNameIgnoreCase("Chetan")).thenReturn(List.of(entity(1)));
        assertEquals("Chetan", service.searchByPassengerName("Chetan").get(0).getPassengerName());
    }
}
