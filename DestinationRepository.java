package com.tourbooking.repository;

import com.tourbooking.model.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DestinationRepository extends JpaRepository<Destination, Integer> {

    Optional<Destination> findByNameIgnoreCase(String name);

    @Query("SELECT COUNT(t) > 0 FROM Tour t WHERE t.destination.id = :id")
    boolean hasTours(@Param("id") Integer id);
}