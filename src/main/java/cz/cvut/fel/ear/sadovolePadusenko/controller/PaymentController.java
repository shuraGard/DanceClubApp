package cz.cvut.fel.ear.sadovolePadusenko.controller;

import cz.cvut.fel.ear.sadovolePadusenko.model.Payment;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.service.PaymentService;
import cz.cvut.fel.ear.sadovolePadusenko.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    public PaymentController(PaymentService paymentService, UserService userService) {
        this.paymentService = paymentService;
        this.userService = userService;
    }

    /**
     * (1) Получить все платежи конкретного пользователя
     *     (ADMIN видит любого, USER - только себя).
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<List<Payment>> getPaymentsByUser(@PathVariable Integer userId, Principal principal) {
        User current = userService.getUserByUsername(principal.getName());
        if (current == null) {
            return ResponseEntity.status(401).build();
        }
        // Если не админ, проверим, что userId == currentUserId
        if (!current.isAdmin() && !current.getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        List<Payment> payments = paymentService.getPaymentsByUserId(userId);
        return ResponseEntity.ok(payments);
    }

    /**
     * (2) Найти все платежи, у которых amount > minAmount
     *     (ADMIN).
     */
    @GetMapping("/greater-than/{minAmount}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Payment> getPaymentsGreaterThan(@PathVariable BigDecimal minAmount) {
        return paymentService.getPaymentsGreaterThan(minAmount);
    }

    /**
     * (3) Создать новый платёж
     *     (ADMIN или сам пользователь для себя).
     */
    @PostMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Void> createPayment(@PathVariable Integer userId,
                                              @RequestBody Payment payment,
                                              Principal principal) {
        User current = userService.getUserByUsername(principal.getName());
        if (current == null) {
            return ResponseEntity.status(401).build();
        }
        if (!current.isAdmin() && !current.getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        User owner = userService.getUserById(userId);
        if (owner == null) {
            return ResponseEntity.notFound().build();
        }
        payment.setOwner(owner);
        paymentService.persist(payment);
        return ResponseEntity.ok().build();
    }
}