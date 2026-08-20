package cz.cvut.fel.ear.sadovolePadusenko.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Training extends AbstractEntity {

    @Basic(optional = false)
    @Column(name = "date_and_time", nullable = false)
    private LocalDateTime dateAndTime;

    @Basic(optional = false)
    @Column(name = "capacity", nullable = false)
    private int capacity;

    /**
     * "Группа" – владелец. Со стороны Group стоит cascade=ALL (OneToMany).
     */
    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    /**
     * Многие пользователи могут быть записаны на тренировку.
     * Обычно здесь не используем cascade=ALL, чтобы удаление тренировки
     * не удаляло пользователей из базы, а только ссылку в связующей таблице.
     */
    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "user_training",
            joinColumns = @JoinColumn(name = "training_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> users;

    // -----------------------------
    // Геттеры и сеттеры
    // -----------------------------
    public LocalDateTime getDateAndTime() {
        return dateAndTime;
    }
    public void setDateAndTime(LocalDateTime dateAndTime) {
        this.dateAndTime = dateAndTime;
    }

    public Group getGroup() {
        return group;
    }
    public void setGroup(Group group) {
        this.group = group;
    }

    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<User> getUsers() {
        return users;
    }
    public void setUsers(List<User> users) {
        this.users = users;
    }
}