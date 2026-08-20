package cz.cvut.fel.ear.sadovolePadusenko.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Entity
@Table(name = "EAR_USER")
@NamedQueries({
        @NamedQuery(name = "User.findByUsername", query = "SELECT u FROM User u WHERE u.username = :username")
})
public class User extends AbstractEntity {

    @Basic(optional = false)
    @Column(name="first_name", nullable = false)
    private String firstName;

    @Basic(optional = false)
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Basic(optional = false)
    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Basic(optional = false)
    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role;

    /**
     * Список подписок пользователя.
     * Каскад = ALL означает, что при сохранении/обновлении/удалении User
     * соответствующие Subscription тоже будут обрабатываться автоматически.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Subscription> subscriptions;

    /**
     * Список платежей пользователя с каскадным поведением.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateAndTime DESC")
    private List<Payment> payments;

    /**
     * Список тренировок, на которые записан пользователь (ManyToMany).
     * Обычно каскад не ставят, чтобы удаление пользователя
     * не удаляло сами Trainings из базы, а только связь.
     */
    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "user_training",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "training_id")
    )
    private List<Training> trainings;

    public User() {

    }

    // -----------------------------
    // Геттеры и сеттеры
    // -----------------------------
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public void encodePassword(PasswordEncoder encoder) {
        this.password = encoder.encode(password);
    }

    public void erasePassword() {
        this.password = null;
    }

    public Role getRole() {
        return role;
    }
    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }
    public void setSubscriptions(List<Subscription> subscriptions) {
        this.subscriptions = subscriptions;
    }

    /**
     * Удобный метод, чтобы добавить одну Subscription в список.
     */
    public void setSubscriptions(Subscription subscription) {
        subscriptions.add(subscription);
    }

    public List<Payment> getPayments() {
        return payments;
    }
    public void setPayments(Payment payment) {
        payments.add(payment);
    }

    public List<Training> getTrainings() {
        return trainings;
    }
    public void setTrainings(List<Training> trainings) {
        this.trainings = trainings;
    }
}

