package cz.cvut.fel.ear.sadovolePadusenko.dao;


import cz.cvut.fel.ear.sadovolePadusenko.exception.PersistenceException;
import cz.cvut.fel.ear.sadovolePadusenko.model.Group;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class GroupDao extends BaseDao<Group> {

    public GroupDao() {
        super(Group.class);
    }


    public List<Group> findByName(String groupName) {
        try {
            return em.createQuery("SELECT g FROM Group g WHERE g.groupName = :groupName", Group.class)
                    .setParameter("groupName", groupName)
                    .getResultList();
        } catch (RuntimeException e) {
            throw new PersistenceException(e);
        }
    }

}
