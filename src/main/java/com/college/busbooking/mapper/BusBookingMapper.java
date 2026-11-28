package com.college.busbooking.mapper;

import com.college.busbooking.dto.BusBookingDTO;
import com.college.busbooking.entity.BusBooking;
import org.springframework.stereotype.Component;

import java.util.List;

/** Converts between the BusBooking entity and BusBookingDTO. */
@Component
public class BusBookingMapper {

    public BusBookingDTO toDto(BusBooking e) {
        if (e == null) return null;
        BusBookingDTO d = new BusBookingDTO();
        d.setBookingId(e.getBookingId());
        d.setPassengerName(e.getPassengerName());
        d.setBusNumber(e.getBusNumber());
        d.setSource(e.getSource());
        d.setDestination(e.getDestination());
        d.setTravelDate(e.getTravelDate());
        d.setSeatNumber(e.getSeatNumber());
        d.setTicketFare(e.getTicketFare());
        return d;
    }

    public BusBooking toEntity(BusBookingDTO d) {
        if (d == null) return null;
        BusBooking e = new BusBooking();
        e.setBookingId(d.getBookingId());
        e.setPassengerName(d.getPassengerName());
        e.setBusNumber(d.getBusNumber());
        e.setSource(d.getSource());
        e.setDestination(d.getDestination());
        e.setTravelDate(d.getTravelDate());
        e.setSeatNumber(d.getSeatNumber());
        e.setTicketFare(d.getTicketFare());
        return e;
    }

    public List<BusBookingDTO> toDtoList(List<BusBooking> list) {
        return list.stream().map(this::toDto).toList();
    }
}
