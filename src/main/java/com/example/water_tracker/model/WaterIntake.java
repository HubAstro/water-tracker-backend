package com.example.water_tracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_intakes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "date"})
})
public class WaterIntake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;

    private LocalDate date;

    private LocalDateTime addedTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Constructors
    public WaterIntake() {}

    public WaterIntake(int quantity, LocalDate date, LocalDateTime addedTime, User user) {
        this.quantity = quantity;
        this.date = date;
        this.addedTime = addedTime;
        this.user = user;
    }

    // Getters & Setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    public LocalDate getDate() { return date; }

    public void setDate(LocalDate date) { this.date = date; }

    public LocalDateTime getAddedTime() { return addedTime; }

    public void setAddedTime(LocalDateTime addedTime) { this.addedTime = addedTime; }

    public User getUser() { return user; }

    public void setUser(User user) { this.user = user; }
}
