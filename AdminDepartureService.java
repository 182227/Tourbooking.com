package com.tourbooking.service;

import com.tourbooking.model.Departure;
import com.tourbooking.model.DepartureForm;
import com.tourbooking.model.Tour;
import com.tourbooking.repository.BookingRepository;
import com.tourbooking.repository.DepartureRepository;
import com.tourbooking.repository.TourRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminDepartureService {

    private final TourRepository tourRepository;
    private final DepartureRepository departureRepository;
    private final BookingRepository bookingRepository;

    public AdminDepartureService(TourRepository tourRepository,
                                 DepartureRepository departureRepository,
                                 BookingRepository bookingRepository) {
        this.tourRepository = tourRepository;
        this.departureRepository = departureRepository;
        this.bookingRepository = bookingRepository;
    }

    public Tour getTour(Integer tourId) {
        return tourRepository.findById(tourId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tour not found"));
    }

    public Departure getDeparture(Integer id) {
        return departureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Departure not found"));
    }

    public DepartureForm toForm(Departure departure) {
        DepartureForm form = new DepartureForm();
        form.setDepartureDate(departure.getDepartureDate());
        form.setTotalSeats(departure.getTotalSeats());
        return form;
    }

    @Transactional
    public Departure create(Integer tourId, DepartureForm form) {
        Departure departure = new Departure();
        departure.setTour(getTour(tourId));
        departure.setDepartureDate(form.getDepartureDate());
        departure.setTotalSeats(form.getTotalSeats());
        departure.setSeatsAvailable(form.getTotalSeats());
        return departureRepository.save(departure);
    }

    /**
     * Seats already sold = total_seats - seats_available. The new capacity cannot be
     * lower than that, and seats_available is recalculated from the new capacity.
     */
    @Transactional
    public Departure update(Integer id, DepartureForm form) {
        Departure departure = getDeparture(id);
        int sold = departure.getTotalSeats() - departure.getSeatsAvailable();
        if (form.getTotalSeats() < sold) {
            throw new IllegalArgumentException(
                    sold + " seats are already booked, so capacity cannot be lower than " + sold);
        }
        departure.setDepartureDate(form.getDepartureDate());
        departure.setTotalSeats(form.getTotalSeats());
        departure.setSeatsAvailable(form.getTotalSeats() - sold);
        return departureRepository.save(departure);
    }

    @Transactional
    public void delete(Integer id) {
        Departure departure = getDeparture(id);
        if (bookingRepository.existsForDeparture(id)) {
            throw new IllegalStateException(
                    "This departure already has bookings, so it cannot be deleted. "
                    + "Cancel the bookings first, or lower the capacity instead.");
        }
        departureRepository.delete(departure);
    }
}
