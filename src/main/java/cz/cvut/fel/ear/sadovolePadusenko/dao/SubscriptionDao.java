package cz.cvut.fel.ear.sadovolePadusenko.dao;


import cz.cvut.fel.ear.sadovolePadusenko.exception.PersistenceException;
import cz.cvut.fel.ear.sadovolePadusenko.model.Subscription;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SubscriptionDao extends BaseDao<Subscription> {

    public SubscriptionDao() {
        super(Subscription.class);
    }

    public Subscription findActiveSubscriptionByOwner(User owner) {
        try {
            return em.createQuery(
                            "SELECT s FROM Subscription s WHERE s.owner = :owner AND s.endDate > CURRENT_DATE",
                            Subscription.class
                    )
                    .setParameter("owner", owner)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public List<Subscription> findAllByOwner(User owner) {
        try {
            TypedQuery<Subscription> query = em.createQuery(
                    "SELECT s FROM Subscription s WHERE s.owner = :owner", Subscription.class
            );
            query.setParameter("owner", owner);
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new PersistenceException(e);
        }
    }
}
