package cz.cvut.fel.ear.sadovolePadusenko.dao;


import cz.cvut.fel.ear.sadovolePadusenko.exception.PersistenceException;
import cz.cvut.fel.ear.sadovolePadusenko.model.Payment;
import jakarta.persistence.TypedQuery;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class PaymentDao extends BaseDao<Payment> {

    public PaymentDao() {
        super(Payment.class);
    }

    public List<Payment> findAllByUserId(Integer userId) {
        try {
            TypedQuery<Payment> query = em.createQuery(
                    "SELECT p FROM Payment p WHERE p.owner.id = :userId", Payment.class);
            query.setParameter("userId", userId);
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new PersistenceException(e);
        }
    }
    public List<Payment> findByAmountGreaterThan(BigDecimal minAmount) {
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            // Создаём CriteriaQuery, результатом будет Payment.
            CriteriaQuery<Payment> cq = cb.createQuery(Payment.class);
            Root<Payment> root = cq.from(Payment.class);

            // Условие: amount > minAmount
            cq.select(root).where(cb.greaterThan(root.get("amount"), minAmount));

            TypedQuery<Payment> query = em.createQuery(cq);
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new PersistenceException("Failed to fetch payments with Criteria API", e);
        }
    }
}
