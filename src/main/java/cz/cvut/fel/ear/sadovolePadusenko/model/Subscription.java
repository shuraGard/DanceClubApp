package cz.cvut.fel.ear.sadovolePadusenko.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "subscription_entity")
public class Subscription extends AbstractEntity {

    @Basic(optional = false)
    @Column(name = "start_date")
    private LocalDate startDate;

    @Basic(optional = false)
    @Column(name = "end_date")
    private LocalDate endDate;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    @Basic(optional = false)
    @Column(name = "available_trainings")
    private int availableTrainings;

    public Subscription() {
    }

    public Subscription(LocalDate startDate, LocalDate endDate, User owner) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.owner = owner;
    }

    // -----------------------------
    // Геттеры и сеттеры
    // -----------------------------
    public LocalDate getStartDate() {
        return startDate;
    }
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public User getOwner() {
        return owner;
    }
    public void setOwner(User owner) {
        this.owner = owner;
    }

    public int getAvailableTrainings() {
        return availableTrainings;
    }
    public void setAvailableTrainings(int availableTrainings) {
        this.availableTrainings = availableTrainings;
    }
}
