package cz.cvut.fel.ear.sadovolePadusenko.service;

import cz.cvut.fel.ear.sadovolePadusenko.dao.PaymentDao;
import cz.cvut.fel.ear.sadovolePadusenko.model.Payment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentDao paymentDao;

    public PaymentService(PaymentDao paymentDao) {
        this.paymentDao = paymentDao;
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByUserId(Integer userId) {
        return paymentDao.findAllByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsGreaterThan(BigDecimal minAmount) {
        return paymentDao.findByAmountGreaterThan(minAmount);
    }

    @Transactional
    public void persist(Payment p) {
        paymentDao.persist(p);
    }

    @Transactional
    public void remove(Payment p) {
        paymentDao.remove(p);
    }
}