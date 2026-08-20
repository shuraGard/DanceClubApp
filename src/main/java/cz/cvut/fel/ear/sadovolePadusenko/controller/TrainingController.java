package cz.cvut.fel.ear.sadovolePadusenko.controller;

import cz.cvut.fel.ear.sadovolePadusenko.model.Training;
import cz.cvut.fel.ear.sadovolePadusenko.service.TrainingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/trainings")
public class TrainingController {

    private final TrainingService trainingService;

    public TrainingController(TrainingService service) {
        this.trainingService = service;
    }

    /**
     * (1) Получить все тренировки - ADMIN/USER
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<Training> getAllTrainings() {
        return trainingService.findAll();
    }

    /**
     * (2) Получить тренировку по ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Training> getTraining(@PathVariable Integer id) {
        Training t = trainingService.find(id);
        if (t == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(t);
    }

    /**
     * (3) Создать тренировку - только ADMIN
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createTraining(@RequestBody Training t) {
        trainingService.persist(t);
        return ResponseEntity.ok().build();
    }

    /**
     * (4) Обновить тренировку - только ADMIN
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateTraining(@PathVariable Integer id, @RequestBody Training newData) {
        Training existing = trainingService.find(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        existing.setDateAndTime(newData.getDateAndTime());
        existing.setCapacity(newData.getCapacity());
        existing.setGroup(newData.getGroup());
        trainingService.update(existing);
        return ResponseEntity.ok().build();
    }

    /**
     * (5) Удалить тренировку - только ADMIN
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTraining(@PathVariable Integer id) {
        Training existing = trainingService.find(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        trainingService.remove(existing);
        return ResponseEntity.noContent().build();
    }

    /**
     * (6) Получить тренировки на следующую неделю
     */
    @GetMapping("/next-week")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<Training> getTrainingsNextWeek() {
        return trainingService.findTrainingsInNextWeek();
    }

    /**
     * (7) Записаться на тренировку - USER
     */
    @PostMapping("/{id}/sign-up")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> signUpForTraining(@PathVariable Integer id, Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().body("Not logged in");
        }
        boolean result = trainingService.signUpUser(id, principal.getName());
        if (!result) {
            return ResponseEntity.badRequest().body("Cannot sign up for training!");
        }
        return ResponseEntity.ok("Signed up successfully");
    }

    /**
     * (8) Отписаться от тренировки (до 8 часов) - USER
     */
    @PostMapping("/{id}/unsubscribe")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> unsubscribeFromTraining(@PathVariable Integer id, Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().body("Not logged in");
        }
        boolean result = trainingService.unsubscribeUser(id, principal.getName());
        if (!result) {
            return ResponseEntity.badRequest().body("Cannot unsubscribe!");
        }
        return ResponseEntity.ok("Unsubscribed successfully");
    }

    @PostMapping("/{oldTrainingId}/reschedule/{newTrainingId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> rescheduleTraining(
            @PathVariable Integer oldTrainingId,
            @PathVariable Integer newTrainingId,
            Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().body("Not logged in");
        }
        String username = principal.getName();
        boolean result = trainingService.rescheduleUser(oldTrainingId, newTrainingId, username);
        if (!result) {
            return ResponseEntity.badRequest().body("Cannot reschedule!");
        }
        return ResponseEntity.ok("Rescheduled successfully!");
    }

}
