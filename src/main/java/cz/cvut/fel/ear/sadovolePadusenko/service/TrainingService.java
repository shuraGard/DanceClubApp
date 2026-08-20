package cz.cvut.fel.ear.sadovolePadusenko.service;


import cz.cvut.fel.ear.sadovolePadusenko.dao.TrainingDao;
import cz.cvut.fel.ear.sadovolePadusenko.dao.UserDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.Training;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TrainingService {

    private final TrainingDao trainingDao;
    private final UserDao userDao;

    public TrainingService(TrainingDao trainingDao, UserDao userDao) {
        this.trainingDao = trainingDao;
        this.userDao = userDao;
    }

    @Transactional(readOnly = true)
    public Training find(Integer id) {
        return trainingDao.find(id);
    }

    @Transactional(readOnly = true)
    public List<Training> findAll() {
        return trainingDao.findAll();
    }

    @Transactional
    public void persist(Training training) {
        trainingDao.persist(training);
    }

    @Transactional
    public Training update(Training training) {
        return trainingDao.update(training);
    }

    @Transactional
    public void remove(Training training) {
        trainingDao.remove(training);
    }

    @Transactional(readOnly = true)
    public List<Training> findTrainingsInNextWeek() {
        return trainingDao.findTrainingsInNextWeek();
    }

    /**
     * Записать пользователя (username) на тренировку (trainingId),
     * если есть места, если подписка активна, и если не менее 8 часов...
     * (Логику 8 часов можно для unsubscribe, здесь — capacity, и т.д.)
     */
    @Transactional
    public boolean signUpUser(Integer trainingId, String username) {
        Training t = trainingDao.find(trainingId);
        if (t == null) return false;

        User user = userDao.findByUsername(username);
        if (user == null) return false;

        // Проверяем capacity
        if (t.getUsers().size() >= t.getCapacity()) {
            return false; // нет мест
        }
        // Тут можно проверить активность подписки, если хотите.
        // if (!userService.hasActiveSubscription(user)) return false;

        // Добавляем в связку ManyToMany
        t.getUsers().add(user);
        user.getTrainings().add(t);

        trainingDao.update(t);
        userDao.update(user);
        return true;
    }

    /**
     * Отписаться от тренировки, если осталось >= 8 часов до начала.
     */
    @Transactional
    public boolean unsubscribeUser(Integer trainingId, String username) {
        Training t = trainingDao.find(trainingId);
        if (t == null) return false;

        User user = userDao.findByUsername(username);
        if (user == null) return false;

        // Проверка на 8 часов
        LocalDateTime now = LocalDateTime.now();
        if (t.getDateAndTime().isBefore(now.plusHours(8))) {
            return false; // уже поздно
        }

        t.getUsers().remove(user);
        user.getTrainings().remove(t);

        trainingDao.update(t);
        userDao.update(user);
        return true;
    }

    @Transactional
    public boolean rescheduleUser(Integer oldId, Integer newId, String username) {
        Training oldTraining = trainingDao.find(oldId);
        Training newTraining = trainingDao.find(newId);
        if (oldTraining == null || newTraining == null) return false;

        User user = userDao.findByUsername(username);
        if (user == null) return false;

        // Проверить: можно ли отписаться (не позже чем за 8 часов)
        LocalDateTime now = LocalDateTime.now();
        if (oldTraining.getDateAndTime().isBefore(now.plusHours(8))) {
            return false;
        }

        // Удаляем пользователя из старой тренировки
        oldTraining.getUsers().remove(user);
        user.getTrainings().remove(oldTraining);
        trainingDao.update(oldTraining);

        // Подписываем на новую
        // проверить capacity?
        if (newTraining.getUsers().size() >= newTraining.getCapacity()) {
            return false;
        }
        newTraining.getUsers().add(user);
        user.getTrainings().add(newTraining);

        trainingDao.update(newTraining);
        userDao.update(user);

        return true;
    }

}
