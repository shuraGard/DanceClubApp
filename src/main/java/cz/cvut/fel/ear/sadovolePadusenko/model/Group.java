package cz.cvut.fel.ear.sadovolePadusenko.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
@Table(name = "dance_group")
public class Group extends AbstractEntity {

    @JsonIgnore
    @Column(name = "group_name")
    private String groupName;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "trainer_id")
    private User trainer;

    @Basic(optional = false)
    @Column(name = "dance_style")
    private String danceStyle;

    /**
     * Список тренировок, связанных с этой группой.
     * При удалении группы все её тренировки будут тоже удалены (orphanRemoval).
     */
    @JsonIgnore
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Training> trainings;


    /**
     * Удобный метод для получения всех пользователей, которые записаны
     * на тренировки этой группы (агрегирует пользователей из всех тренировок).
     *
     * Если trainings = null или пустой, то возвращаем пустой список.
     */

    @Transient
    public List<User> getAllParticipantsFromTrainings() {
        if (trainings == null || trainings.isEmpty()) {
            return Collections.emptyList();
        }
        // Берём список всех Training, затем flatMap по списку Users внутри каждого Training
        return trainings.stream()
                .flatMap(t -> {
                    List<User> users = t.getUsers();
                    return users != null ? users.stream() : Stream.empty();
                })
                .distinct() // убираем дубли, если кто-то записан на несколько тренировок
                .collect(Collectors.toList());
    }

    // -----------------------------
    // Геттеры и сеттеры
    // -----------------------------
    public String getGroupName() {
        return groupName;
    }
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public User getTrainer() {
        return trainer;
    }
    public void setTrainer(User trainer) {
        this.trainer = trainer;
    }

    public String getDanceStyle() {
        return danceStyle;
    }
    public void setDanceStyle(String danceStyle) {
        this.danceStyle = danceStyle;
    }

    public List<Training> getTrainings() {
        return trainings;
    }
    public void setTrainings(List<Training> trainings) {
        this.trainings = trainings;
    }
}