package cz.cvut.fel.ear.sadovolePadusenko.controller;

import cz.cvut.fel.ear.sadovolePadusenko.model.Subscription;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import cz.cvut.fel.ear.sadovolePadusenko.service.SubscriptionService;
import cz.cvut.fel.ear.sadovolePadusenko.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final UserService userService;

    public SubscriptionController(SubscriptionService subService, UserService userService) {
        this.subscriptionService = subService;
        this.userService = userService;
    }

    /**
     * (1) Посмотреть свою активную подписку (USER).
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Subscription> getMyActiveSubscription(Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().build();
        }
        User me = userService.getUserByUsername(principal.getName());
        if (me == null) {
            return ResponseEntity.notFound().build();
        }
        Subscription active = subscriptionService.findByOwner(me);
        if (active == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(active);
    }

    /**
     * (2) Список всех подписок конкретного пользователя
     *     (ADMIN видит любого, USER видит только себя).
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<List<Subscription>> getSubscriptionsByUser(@PathVariable("userId") Integer userId,
                                                                     Principal principal) {
        User current = userService.getUserByUsername(principal.getName());
        if (current == null) {
            return ResponseEntity.status(401).build();
        }
        // Если не админ, проверяем, что userId == currentUserId
        if (!current.isAdmin() && !current.getId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        User owner = userService.getUserById(userId);
        if (owner == null) {
            return ResponseEntity.notFound().build();
        }
        List<Subscription> subs = subscriptionService.findAllByOwner(owner);
        return ResponseEntity.ok(subs);
    }

    /**
     * (3) Создать подписку для пользователя (ADMIN).
     */
    @PostMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createSubscriptionForUser(@PathVariable Integer userId,
                                                          @RequestBody Subscription sub) {
        User owner = userService.getUserById(userId);
        if (owner == null) {
            return ResponseEntity.notFound().build();
        }
        sub.setOwner(owner);
        subscriptionService.persist(sub);
        return ResponseEntity.ok().build();
    }

    /**
     * (4) Удалить подписку (только ADMIN).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Integer id) {
        Subscription s = subscriptionService.find(id);
        if (s == null) {
            return ResponseEntity.notFound().build();
        }
        subscriptionService.remove(s);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/me/remaining")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Integer> getRemainingVisits(Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().build();
        }
        User me = userService.getUserByUsername(principal.getName());
        if (me == null) {
            return ResponseEntity.notFound().build();
        }

        Subscription active = subscriptionService.findByOwner(me);
        if (active == null) {
            return ResponseEntity.notFound().build();
        }

        int remaining = active.getAvailableTrainings();
        return ResponseEntity.ok(remaining);
    }

}
