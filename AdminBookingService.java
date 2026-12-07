package com.tourbooking.service;

import com.tourbooking.model.Booking;
import com.tourbooking.repository.BookingRepository;
import com.tourbooking.repository.DepartureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class AdminBookingService {

    public static final Set<String> STATUSES = Set.of("PENDING", "CONFIRMED", "CANCELLED");

    private final BookingRepository bookingRepository;
    private final DepartureRepository departureRepository;

    public AdminBookingService(BookingRepository bookingRepository,
                               DepartureRepository departureRepository) {
        this.bookingRepository = bookingRepository;
        this.departureRepository = departureRepository;
    }

    public List<Booking> getBookings(String status) {
        if (status != null && STATUSES.contains(status)) {
            return bookingRepository.findByStatusOrderByBookedAtDesc(status);
        }
        return bookingRepository.findAllByOrderByBookedAtDesc();
    }

    /**
     * PENDING can become CONFIRMED or CANCELLED, CONFIRMED can become CANCELLED,
     * and CANCELLED is final. Cancelling gives the seats back to the departure.
     */
    @Transactional
    public void changeStatus(Integer bookingId, String newStatus) {
        if (!"CONFIRMED".equals(newStatus) && !"CANCELLED".equals(newStatus)) {
            throw new IllegalStateException("Unknown status");
        }
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        String current = booking.getStatus();
        if ("CANCELLED".equals(current)) {
            throw new IllegalStateException("A cancelled booking cannot be changed");
        }
        if (current.equals(newStatus)) {
            throw new IllegalStateException("The booking is already " + newStatus.toLowerCase());
        }

        if ("CANCELLED".equals(newStatus)) {
            departureRepository.releaseSeats(booking.getDeparture().getId(), booking.getNumSeats());
        }
        booking.setStatus(newStatus);
        bookingRepository.save(booking);
    }
}
