package com.tourbooking.service;

import com.tourbooking.model.Booking;
import com.tourbooking.model.Payment;
import com.tourbooking.repository.BookingRepository;
import com.tourbooking.repository.DepartureRepository;
import com.tourbooking.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Demo payment. No real money moves and no card details are stored.
 * Only the method, amount, status and a reference are saved.
 */
@Service
public class PaymentService {

    private static final Set<String> METHODS = Set.of("CARD", "KBZPAY", "WAVE");

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final DepartureRepository departureRepository;

    public PaymentService(BookingRepository bookingRepository,
                          PaymentRepository paymentRepository,
                          DepartureRepository departureRepository) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.departureRepository = departureRepository;
    }

    @Transactional
    public Payment pay(String bookingRef, String email, String method, boolean simulateFailure) {
        if (method == null || !METHODS.contains(method)) {
            throw new IllegalArgumentException("Please choose a payment method");
        }
        Booking booking = bookingRepository.findByBookingRefAndUserEmail(bookingRef, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if ("CONFIRMED".equals(booking.getStatus())) {
            throw new IllegalStateException("This booking is already paid");
        }
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new IllegalStateException(
                    "This booking was cancelled, so it cannot be paid. Please make a new booking.");
        }
        if (LocalDateTime.now().isAfter(booking.getPayBy())) {
            throw new IllegalStateException(
                    "The payment time has passed. The booking will be cancelled and the seats released.");
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setMethod(method);
        payment.setAmount(booking.getTotalPrice());
        payment.setStatus(simulateFailure ? "FAILED" : "PAID");
        payment.setTransactionRef("PAY" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
        paymentRepository.save(payment);

        if (!simulateFailure) {
            int changed = bookingRepository.transitionStatus(booking.getId(), "PENDING", "CONFIRMED");
            if (changed == 0) {
                // The booking was cancelled at the same moment. Rolling back removes this payment record too.
                throw new IllegalStateException("This booking can no longer be paid");
            }
        }
        return payment;
    }

    /** Runs every minute. Cancels unpaid bookings after the time limit and gives the seats back. */
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void cancelUnpaidBookings() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(Booking.PAY_WITHIN_MINUTES);
        for (Booking booking : bookingRepository.findByStatusAndBookedAtBefore("PENDING", cutoff)) {
            int changed = bookingRepository.transitionStatus(booking.getId(), "PENDING", "CANCELLED");
            if (changed == 1) {
                departureRepository.releaseSeats(booking.getDeparture().getId(), booking.getNumSeats());
            }
        }
    }
}
