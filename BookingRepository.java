package com.tourbooking.repository;

import com.tourbooking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    Optional<Booking> findByBookingRefAndUserEmail(String bookingRef, String email);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.departure.tour.id = :tourId")
    boolean existsForTour(@Param("tourId") Integer tourId);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.departure.id = :departureId")
    boolean existsForDeparture(@Param("departureId") Integer departureId);

    List<Booking> findAllByOrderByBookedAtDesc();

    List<Booking> findByStatusOrderByBookedAtDesc(String status);

    List<Booking> findByStatusAndBookedAtBefore(String status, LocalDateTime time);

    /**
     * Changes the status only if the booking still has the expected old status.
     * Returns 1 when it changed and 0 when someone else changed it first.
     */
    @Modifying
    @Query("UPDATE Booking b SET b.status = :to WHERE b.id = :id AND b.status = :from")
    int transitionStatus(@Param("id") Integer id, @Param("from") String from, @Param("to") String to);
}
