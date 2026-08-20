package cz.cvut.fel.ear.sadovolePadusenko.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Payment extends AbstractEntity {

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Basic
    @Column(name = "date_and_time", nullable = false)
    private LocalDateTime dateAndTime;

    @Basic
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    public User getOwner() {
        return owner;
    }
    public void setOwner(User owner) {
        this.owner = owner;
    }

    public LocalDateTime getDateAndTime() {
        return dateAndTime;
    }
    public void setDateAndTime(LocalDateTime dateAndTime) {
        this.dateAndTime = dateAndTime;
    }

    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}