package cz.cvut.fel.ear.sadovolePadusenko.dao;


import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import jakarta.persistence.NoResultException;

import org.springframework.stereotype.Repository;

@Repository
public class UserDao extends BaseDao<User> {

    public UserDao() {
        super(User.class);
    }

    public User findByUsername(String username) {
        try {
            return em.createNamedQuery("User.findByUsername", User.class).setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
