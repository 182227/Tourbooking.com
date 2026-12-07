package com.tourbooking.service;

import com.tourbooking.model.Destination;
import com.tourbooking.repository.DestinationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminDestinationService {

    private final DestinationRepository destinationRepository;

    public AdminDestinationService(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    public List<Destination> getAll() {
        return destinationRepository.findAll(Sort.by("name"));
    }

    @Transactional
    public void add(String name, String country) {
        String cleanName = clean(name, "Destination name");
        String cleanCountry = clean(country, "Country");
        if (destinationRepository.findByNameIgnoreCase(cleanName).isPresent()) {
            throw new IllegalArgumentException("This destination already exists");
        }
        Destination destination = new Destination();
        destination.setName(cleanName);
        destination.setCountry(cleanCountry);
        destinationRepository.save(destination);
    }

    @Transactional
    public void update(Integer id, String name, String country) {
        Destination destination = get(id);
        String cleanName = clean(name, "Destination name");
        String cleanCountry = clean(country, "Country");
        destinationRepository.findByNameIgnoreCase(cleanName).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new IllegalArgumentException("Another destination already uses this name");
            }
        });
        destination.setName(cleanName);
        destination.setCountry(cleanCountry);
        destinationRepository.save(destination);
    }

    @Transactional
    public void delete(Integer id) {
        Destination destination = get(id);
        if (destinationRepository.hasTours(id)) {
            throw new IllegalStateException(
                    "Some tours use this destination, so it cannot be deleted. Change or delete those tours first.");
        }
        destinationRepository.delete(destination);
    }

    private Destination get(Integer id) {
        return destinationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found"));
    }

    private String clean(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException(label + " must be 100 characters or less");
        }
        return trimmed;
    }
}
