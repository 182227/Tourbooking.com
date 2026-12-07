package com.tourbooking.repository;

import com.tourbooking.model.Departure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepartureRepository extends JpaRepository<Departure, Integer> {

    /**
     * Takes seats only if enough are left. The check and the update happen in one
     * SQL statement, so two people cannot take the same last seat.
     * Returns 1 when the seats were reserved and 0 when there were not enough.
     */
    @Modifying
    @Query("UPDATE Departure d SET d.seatsAvailable = d.seatsAvailable - :n "
         + "WHERE d.id = :id AND d.seatsAvailable >= :n")
    int reserveSeats(@Param("id") Integer id, @Param("n") int n);

    /** Gives seats back when a booking is cancelled. */
    @Modifying
    @Query("UPDATE Departure d SET d.seatsAvailable = d.seatsAvailable + :n WHERE d.id = :id")
    int releaseSeats(@Param("id") Integer id, @Param("n") int n);
}
