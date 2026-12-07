package com.tourbooking.repository;

import com.tourbooking.model.Tour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TourRepository extends JpaRepository<Tour, Integer> {

    List<Tour> findByActiveTrue();

    @Query("""
            SELECT t FROM Tour t
            WHERE t.active = true
              AND (:destinationId IS NULL OR t.destination.id = :destinationId)
              AND (:maxPrice IS NULL OR t.price <= :maxPrice)
              AND (:date IS NULL OR EXISTS (
                    SELECT d FROM Departure d
                    WHERE d.tour = t AND d.departureDate >= :date))
            ORDER BY t.title
            """)
    List<Tour> search(@Param("destinationId") Integer destinationId,
                      @Param("maxPrice") BigDecimal maxPrice,
                      @Param("date") LocalDate date);
}