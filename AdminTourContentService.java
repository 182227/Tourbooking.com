package com.tourbooking.service;

import com.tourbooking.model.ItineraryDay;
import com.tourbooking.model.Tour;
import com.tourbooking.model.TourInclusion;
import com.tourbooking.repository.ItineraryDayRepository;
import com.tourbooking.repository.TourInclusionRepository;
import com.tourbooking.repository.TourRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminTourContentService {

    private final TourRepository tourRepository;
    private final ItineraryDayRepository dayRepository;
    private final TourInclusionRepository inclusionRepository;

    public AdminTourContentService(TourRepository tourRepository,
                                   ItineraryDayRepository dayRepository,
                                   TourInclusionRepository inclusionRepository) {
        this.tourRepository = tourRepository;
        this.dayRepository = dayRepository;
        this.inclusionRepository = inclusionRepository;
    }

    public Tour getTour(Integer id) {
        return tourRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour not found"));
    }

    public ItineraryDay getDay(Integer id) {
        return dayRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Itinerary day not found"));
    }

    public TourInclusion getInclusion(Integer id) {
        return inclusionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inclusion not found"));
    }

    // ---------- itinerary ----------

    @Transactional
    public void addDay(Integer tourId, Integer dayNo, String title, String details) {
        Tour tour = getTour(tourId);
        validateDay(dayNo, title, details);
        checkDuplicateDay(tour, dayNo, null);
        ItineraryDay day = new ItineraryDay();
        day.setTour(tour);
        fillDay(day, dayNo, title, details);
        dayRepository.save(day);
    }

    @Transactional
    public void updateDay(Integer id, Integer dayNo, String title, String details) {
        ItineraryDay day = getDay(id);
        validateDay(dayNo, title, details);
        checkDuplicateDay(day.getTour(), dayNo, id);
        fillDay(day, dayNo, title, details);
        dayRepository.save(day);
    }

    @Transactional
    public void deleteDay(Integer id) {
        dayRepository.delete(getDay(id));
    }

    private void validateDay(Integer dayNo, String title, String details) {
        if (dayNo == null || dayNo < 1 || dayNo > 60) {
            throw new IllegalArgumentException("Day number must be between 1 and 60");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Day title is required");
        }
        if (title.trim().length() > 150) {
            throw new IllegalArgumentException("Day title must be 150 characters or less");
        }
        if (details != null && details.length() > 2000) {
            throw new IllegalArgumentException("Day details must be 2000 characters or less");
        }
    }

    private void checkDuplicateDay(Tour tour, Integer dayNo, Integer excludeId) {
        boolean duplicate = tour.getItineraryDays().stream()
                .anyMatch(d -> d.getDayNo().equals(dayNo) && !d.getId().equals(excludeId));
        if (duplicate) {
            throw new IllegalArgumentException("Day " + dayNo + " already exists for this tour");
        }
    }

    private void fillDay(ItineraryDay day, Integer dayNo, String title, String details) {
        day.setDayNo(dayNo);
        day.setTitle(title.trim());
        day.setDetails(details == null || details.isBlank() ? null : details.trim());
    }

    // ---------- inclusions ----------

    @Transactional
    public void addInclusion(Integer tourId, String item, boolean included) {
        Tour tour = getTour(tourId);
        String clean = cleanItem(item);
        TourInclusion inclusion = new TourInclusion();
        inclusion.setTour(tour);
        inclusion.setItem(clean);
        inclusion.setIncluded(included);
        inclusionRepository.save(inclusion);
    }

    @Transactional
    public void updateInclusion(Integer id, String item, boolean included) {
        TourInclusion inclusion = getInclusion(id);
        inclusion.setItem(cleanItem(item));
        inclusion.setIncluded(included);
        inclusionRepository.save(inclusion);
    }

    @Transactional
    public void deleteInclusion(Integer id) {
        inclusionRepository.delete(getInclusion(id));
    }

    private String cleanItem(String item) {
        if (item == null || item.isBlank()) {
            throw new IllegalArgumentException("Inclusion text is required");
        }
        String trimmed = item.trim();
        if (trimmed.length() > 150) {
            throw new IllegalArgumentException("Inclusion text must be 150 characters or less");
        }
        return trimmed;
    }
}
