package com.tourbooking.service;

import com.tourbooking.model.Booking;
import com.tourbooking.model.Departure;
import com.tourbooking.model.User;
import com.tourbooking.repository.BookingRepository;
import com.tourbooking.repository.DepartureRepository;
import com.tourbooking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class BookingService {

    private final DepartureRepository departureRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingService(DepartureRepository departureRepository,
                          BookingRepository bookingRepository,
                          UserRepository userRepository) {
        this.departureRepository = departureRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    public Departure getBookableDeparture(Integer departureId) {
        return departureRepository.findById(departureId)
                .filter(d -> d.getTour().isActive())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Departure not found"));
    }

    @Transactional
    public Booking createBooking(String email, Integer departureId, int numSeats) {
        if (numSeats < 1) {
            throw new IllegalArgumentException("Choose at least 1 seat");
        }
        Departure departure = getBookableDeparture(departureId);
        if (departure.getDepartureDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("This departure has already left");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        int reserved = departureRepository.reserveSeats(departureId, numSeats);
        if (reserved == 0) {
            throw new IllegalArgumentException("Not enough seats left");
        }

        Booking booking = new Booking();
        booking.setBookingRef("TB" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
        booking.setUser(user);
        booking.setDeparture(departure);
        booking.setNumSeats(numSeats);
        booking.setTotalPrice(departure.getTour().getPrice().multiply(BigDecimal.valueOf(numSeats)));
        booking.setStatus("PENDING");
        return bookingRepository.save(booking);
    }

    public Booking getMyBooking(String bookingRef, String email) {
        return bookingRepository.findByBookingRefAndUserEmail(bookingRef, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }
}
