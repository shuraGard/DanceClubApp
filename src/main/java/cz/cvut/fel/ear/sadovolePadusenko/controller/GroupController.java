package cz.cvut.fel.ear.sadovolePadusenko.controller;

import cz.cvut.fel.ear.sadovolePadusenko.model.Group;
import cz.cvut.fel.ear.sadovolePadusenko.service.GroupService;
import cz.cvut.fel.ear.sadovolePadusenko.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контроллер для сущности Group
 */
@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService service) {
        this.groupService = service;
    }

    /**
     * (1) Получить все группы - пусть будет доступно всем зарегистрированным
     *    (ADMIN, USER). Если хотите - можно и гостю.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<Group> getAllGroups() {
        return groupService.findAll();
    }

    /**
     * (2) Получить одну группу - ADMIN, USER
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Group> getGroup(@PathVariable Integer id) {
        Group g = groupService.findById(id);
        if (g == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(g);
    }

    /**
     * (3) Создать новую группу - только ADMIN
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createGroup(@RequestBody Group g) {
        groupService.persist(g);
        return ResponseEntity.ok().build();
    }

    /**
     * (4) Обновить группу - только ADMIN
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateGroup(@PathVariable Integer id, @RequestBody Group updated) {
        Group existing = groupService.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        existing.setGroupName(updated.getGroupName());
        existing.setDanceStyle(updated.getDanceStyle());
        existing.setTrainer(updated.getTrainer());
        existing.setTrainings(updated.getTrainings());
        groupService.update(existing);

        return ResponseEntity.ok().build();
    }

    /**
     * (5) Удалить группу - только ADMIN
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteGroup(@PathVariable Integer id) {
        Group existing = groupService.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        groupService.remove(existing);
        return ResponseEntity.noContent().build();
    }

    /**
     * (6) Получить список всех участников (по тренировкам).
     *     Только ADMIN (или тренер).
     */
    @GetMapping("/{id}/participants")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getGroupParticipants(@PathVariable Integer id) {
        Group group = groupService.findById(id);
        if (group == null) {
            return ResponseEntity.notFound().build();
        }
        // Предположим, в GroupService есть метод getAllParticipants(id)
        List<User> users = groupService.getAllParticipants(id);
        return ResponseEntity.ok(users);
    }
}
