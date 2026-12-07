package com.tourbooking.service;

import com.tourbooking.model.Destination;
import com.tourbooking.model.Tour;
import com.tourbooking.repository.DestinationRepository;
import com.tourbooking.repository.TourRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TourService {

    private final TourRepository tourRepository;
    private final DestinationRepository destinationRepository;

    public TourService(TourRepository tourRepository, DestinationRepository destinationRepository) {
        this.tourRepository = tourRepository;
        this.destinationRepository = destinationRepository;
    }

    public List<Tour> getActiveTours() {
        return tourRepository.findByActiveTrue();
    }

    public List<Tour> searchTours(Integer destinationId, LocalDate date, BigDecimal maxPrice) {
        return tourRepository.search(destinationId, maxPrice, date);
    }

    public List<Destination> getDestinations() {
        return destinationRepository.findAll();
    }

    public Tour getActiveTour(Integer id) {
        return tourRepository.findById(id)
                .filter(Tour::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour not found"));
    }
}