package cz.cvut.fel.ear.sadovolePadusenko.service;

import cz.cvut.fel.ear.sadovolePadusenko.dao.GroupDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.Group;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class GroupService {

    private final GroupDao groupDao;

    public GroupService(GroupDao dao) {
        this.groupDao = dao;
    }

    @Transactional
    public void persist(Group g) {
        groupDao.persist(g);
    }

    @Transactional(readOnly = true)
    public Group findById(Integer id) {
        return groupDao.find(id);
    }

    @Transactional(readOnly = true)
    public List<Group> findAll() {
        return groupDao.findAll();
    }

    @Transactional
    public void update(Group g) {
        groupDao.update(g);
    }

    @Transactional
    public void remove(Group g) {
        groupDao.remove(g);
    }

    /**
     * Получить всех участников (через агрегирование тренеровок).
     * Предположим, в Group.java есть метод getAllParticipantsFromTrainings().
     */
    @Transactional(readOnly = true)
    public List<User> getAllParticipants(Integer groupId) {
        Group g = groupDao.find(groupId);
        if (g == null) {
            return Collections.emptyList();
        }
        // Допустим, в сущности Group у вас:
        // public List<User> getAllParticipantsFromTrainings() { ... }
        return g.getAllParticipantsFromTrainings();
    }
}
