package com.tourbooking.service;

import com.tourbooking.model.Destination;
import com.tourbooking.model.Tour;
import com.tourbooking.model.TourForm;
import com.tourbooking.repository.BookingRepository;
import com.tourbooking.repository.DestinationRepository;
import com.tourbooking.repository.TourRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminTourService {

    private final TourRepository tourRepository;
    private final DestinationRepository destinationRepository;
    private final BookingRepository bookingRepository;
    private final ImageStorageService imageStorageService;

    public AdminTourService(TourRepository tourRepository,
                            DestinationRepository destinationRepository,
                            BookingRepository bookingRepository,
                            ImageStorageService imageStorageService) {
        this.tourRepository = tourRepository;
        this.destinationRepository = destinationRepository;
        this.bookingRepository = bookingRepository;
        this.imageStorageService = imageStorageService;
    }

    public List<Tour> getAllTours() {
        return tourRepository.findAll(Sort.by("id"));
    }

    public List<Destination> getDestinations() {
        return destinationRepository.findAll(Sort.by("name"));
    }

    public Tour getTour(Integer id) {
        return tourRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour not found"));
    }

    public TourForm toForm(Tour tour) {
        TourForm form = new TourForm();
        form.setDestinationId(tour.getDestination().getId());
        form.setTitle(tour.getTitle());
        form.setDescription(tour.getDescription());
        form.setDurationDays(tour.getDurationDays());
        form.setPrice(tour.getPrice());
        form.setImageUrl(tour.getImageUrl());
        form.setActive(tour.isActive());
        return form;
    }

    @Transactional
    public Tour create(TourForm form) {
        useUploadedPhoto(form);
        Tour tour = new Tour();
        apply(tour, form);
        return tourRepository.save(tour);
    }

    @Transactional
    public Tour update(Integer id, TourForm form) {
        useUploadedPhoto(form);
        Tour tour = getTour(id);
        apply(tour, form);
        return tourRepository.save(tour);
    }

    @Transactional
    public void delete(Integer id) {
        Tour tour = getTour(id);
        if (bookingRepository.existsForTour(id)) {
            throw new IllegalStateException(
                    "This tour already has bookings, so it cannot be deleted. "
                    + "Edit it and untick Active to hide it from travelers instead.");
        }
        tourRepository.delete(tour);
    }

    /** If a photo was chosen, save it and use it instead of the image link. */
    private void useUploadedPhoto(TourForm form) {
        String stored = imageStorageService.store(form.getImageFile());
        if (stored != null) {
            form.setImageUrl(stored);
        }
    }

    private void apply(Tour tour, TourForm form) {
        Destination destination = destinationRepository.findById(form.getDestinationId())
                .orElseThrow(() -> new IllegalArgumentException("Destination not found"));
        tour.setDestination(destination);
        tour.setTitle(form.getTitle().trim());
        tour.setDescription(form.getDescription());
        tour.setDurationDays(form.getDurationDays());
        tour.setPrice(form.getPrice());
        String image = form.getImageUrl();
        tour.setImageUrl(image == null || image.isBlank() ? null : image.trim());
        tour.setActive(form.isActive());
    }
}