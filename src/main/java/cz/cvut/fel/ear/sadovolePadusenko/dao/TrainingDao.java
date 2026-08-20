package cz.cvut.fel.ear.sadovolePadusenko.dao;

import cz.cvut.fel.ear.sadovolePadusenko.model.Training;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Repository
public class TrainingDao extends BaseDao<Training> {

    public TrainingDao() {
        super(Training.class);
    }
    public List<Training> findTrainingsInNextWeek() {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime oneWeekLater = now.plus(1, ChronoUnit.WEEKS);

            TypedQuery<Training> query = em.createQuery(
                    "SELECT t FROM Training t WHERE t.dateAndTime BETWEEN :now AND :oneWeekLater", Training.class);
            query.setParameter("now", now);
            query.setParameter("oneWeekLater", oneWeekLater);

            return query.getResultList();
        } catch (RuntimeException e) {
            throw new PersistenceException("Error fetching trainings for the next week.", e);
        }
    }

    public List<Training> findAllByGroupId(Integer groupId) {
        try {
            TypedQuery<Training> query = em.createQuery(
                    "SELECT t FROM Training t WHERE t.group.id = :groupId", Training.class);
            query.setParameter("groupId", groupId);
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new PersistenceException(e);
        }
    }
}
