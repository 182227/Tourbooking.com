package com.tourbooking.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tour_inclusions")
public class TourInclusion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "tour_id", nullable = false)
    private Tour tour;

    private String item;

    @Column(name = "is_included")
    private boolean included = true;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Tour getTour() { return tour; }
    public void setTour(Tour tour) { this.tour = tour; }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public boolean isIncluded() { return included; }
    public void setIncluded(boolean included) { this.included = included; }
}
