package com.tourbooking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Booking {

    /** A booking stays PENDING for this long. If it is not paid, it is cancelled. */
    public static final int PAY_WITHIN_MINUTES = 15;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "booking_ref")
    private String bookingRef;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "departure_id", nullable = false)
    private Departure departure;

    @Column(name = "num_seats")
    private Integer numSeats;

    @Column(name = "total_price")
    private BigDecimal totalPrice;

    private String status = "PENDING";

    @Column(name = "booked_at")
    private LocalDateTime bookedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "booking")
    @OrderBy("createdAt DESC")
    private List<Payment> payments = new ArrayList<>();

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getBookingRef() { return bookingRef; }
    public void setBookingRef(String bookingRef) { this.bookingRef = bookingRef; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Departure getDeparture() { return departure; }
    public void setDeparture(Departure departure) { this.departure = departure; }

    public Integer getNumSeats() { return numSeats; }
    public void setNumSeats(Integer numSeats) { this.numSeats = numSeats; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getBookedAt() { return bookedAt; }
    public void setBookedAt(LocalDateTime bookedAt) { this.bookedAt = bookedAt; }

    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }

    /** The time by which the booking must be paid. */
    public LocalDateTime getPayBy() {
        return bookedAt.plusMinutes(PAY_WITHIN_MINUTES);
    }

    public long getPayByMillis() {
        return getPayBy().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public boolean isPaid() {
        return payments.stream().anyMatch(p -> "PAID".equals(p.getStatus()));
    }
}
