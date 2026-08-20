package cz.cvut.fel.ear.sadovolePadusenko.service;


import cz.cvut.fel.ear.sadovolePadusenko.dao.SubscriptionDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.Subscription;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubscriptionService {

    private final SubscriptionDao dao;

    public SubscriptionService(SubscriptionDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void persist(Subscription sub) {
        dao.persist(sub);
    }

    @Transactional
    public void remove(Subscription sub) {
        dao.remove(sub);
    }

    @Transactional(readOnly = true)
    public Subscription find(Integer id) {
        return dao.find(id);
    }

    @Transactional(readOnly = true)
    public Subscription findByOwner(User owner) {
        return dao.findActiveSubscriptionByOwner(owner);
    }

    @Transactional(readOnly = true)
    public List<Subscription> findAllByOwner(User owner) {
        return dao.findAllByOwner(owner);
    }
}







